package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.BushAvoidingNavigation;
import io.github.mykytovych.furryworld.entity.ai.PlayTagGoal;
import io.github.mykytovych.furryworld.entity.ai.RaiseCubGoal;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A peaceful settlement resident with a few fur colors. He never despawns and stays near the stand of his settlement. */
public abstract class ResidentEntity<V extends Enum<V> & StringRepresentable> extends PathfinderMob implements GeoEntity, VariantHolder<V> {
    private static final String VARIANT_KEY = "Variant";
    private static final String HOME_KEY = "Home";
    private static final int ANIMATION_BLEND_TICKS = 5;
    private static final String GROWTH_KEY = "GrowthTicks";
    private static final int HOME_SEARCH_INTERVAL = 200;
    private static final int TICKS_PER_SECOND = 20;
    /** Usually the game plans only 16 blocks ahead and gives up quickly, so mobs end up behind the wall of a house. */
    private static final int LONG_PATH_LENGTH = 48;
    private static final float LONG_PATH_SEARCH_MULTIPLIER = 8.0F;
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(ResidentEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CUB =
            SynchedEntityData.defineId(ResidentEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    /** The stand of his settlement, or null while he does not belong to any. */
    @Nullable
    private BlockPos home;
    /** How long he stays a cub. Only the server knows. */
    private int growthTicks;
    private boolean hasVariant;

    protected ResidentEntity(EntityType<? extends ResidentEntity<V>> type, Level level) {
        super(type, level);
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new BushAvoidingNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new OpenDoorGoal(this, true));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(4, new RaiseCubGoal(this, 0.8));
        goalSelector.addGoal(4, new PlayTagGoal(this, 1.3));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % HOME_SEARCH_INTERVAL == 1) {
            if (home == null) {
                Settlements.findContaining((ServerLevel) level(), blockPosition()).ifPresent(this::settleAt);
            } else if (!isAwayFromHome()) {
                stayAtHome();
            }
        }
        if (isBaby() && --growthTicks <= 0) {
            setBaby(false);
        }
        int healingInterval = ServerConfig.RESIDENT_HEALING_INTERVAL.get() * TICKS_PER_SECOND;
        if (healingInterval > 0 && tickCount % healingInterval == 0 && !isInCombat()) {
            heal(1.0F);
        }
    }

    /** The game forgets the last attacker five seconds after his hit. */
    private boolean isInCombat() {
        return getTarget() != null || getLastHurtByMob() != null;
    }

    @Nullable
    public BlockPos getHome() {
        return home;
    }

    private void setHome(BlockPos home) {
        this.home = home;
        // The settlement has not been measured yet while the world is loading. He learns its real size soon.
        restrictTo(home, ServerConfig.SETTLEMENT_RADIUS.get());
    }

    /** Lets him walk everywhere in his settlement, which may have grown, but not farther. */
    protected void stayAtHome() {
        restrictTo(home, Settlements.getSize((ServerLevel) level(), home).radius());
    }

    public void settleAt(BlockPos stand) {
        setHome(stand);
        Settlements.addResident((ServerLevel) level(), stand, getUUID());
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        // A cub from a spawn egg skips finalizeSpawn, so nobody has chosen his color yet.
        if (!hasVariant && !level().isClientSide()) {
            setVariant(Util.getRandom(variants(), getRandom()));
        }
        if (home != null && level() instanceof ServerLevel serverLevel) {
            Settlements.addResident(serverLevel, home, getUUID());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (home != null && reason.shouldDestroy() && level() instanceof ServerLevel serverLevel) {
            Settlements.removeResident(serverLevel, home, getUUID());
        }
    }

    /** All beds under a roof in his settlement. */
    public List<BlockPos> findShelters() {
        if (home == null) {
            return List.of();
        }
        return Settlements.getSize((ServerLevel) level(), home).beds();
    }

    /** Plans a way next to the position, even if it leads across the whole settlement and around a house. */
    @Nullable
    public Path findLongPath(BlockPos pos) {
        getNavigation().setMaxVisitedNodesMultiplier(LONG_PATH_SEARCH_MULTIPLIER);
        Path path = getNavigation().createPath(pos, 1, LONG_PATH_LENGTH);
        getNavigation().resetMaxVisitedNodesMultiplier();
        return path;
    }

    /** A resident who left his settlement for a while does not hide in its houses. */
    public boolean isAwayFromHome() {
        return false;
    }

    /** Whether he runs from barbarians instead of fighting them. */
    public boolean isTimid() {
        return true;
    }

    @Override
    public boolean isBaby() {
        return entityData.get(CUB);
    }

    @Override
    public void setBaby(boolean baby) {
        entityData.set(CUB, baby);
        growthTicks = baby ? ServerConfig.CUB_GROWTH_TIME.get() * TICKS_PER_SECOND : 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CUB.equals(key)) {
            refreshDimensions();
        }
    }

    /** His home is in this dimension, so he never leaves it. */
    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    /** All fur colors of this resident. */
    protected abstract V[] variants();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
        builder.define(CUB, false);
    }

    @Override
    public V getVariant() {
        return variants()[entityData.get(VARIANT)];
    }

    @Override
    public void setVariant(V variant) {
        entityData.set(VARIANT, variant.ordinal());
        hasVariant = true;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Util.getRandom(variants(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(VARIANT_KEY, getVariant().getSerializedName());
        if (isBaby()) {
            tag.putInt(GROWTH_KEY, growthTicks);
        }
        if (home != null) {
            tag.put(HOME_KEY, NbtUtils.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NbtUtils.readBlockPos(tag, HOME_KEY).ifPresent(this::setHome);
        if (tag.contains(GROWTH_KEY)) {
            setBaby(true);
            growthTicks = tag.getInt(GROWTH_KEY);
        }
        String name = tag.getString(VARIANT_KEY);
        for (V variant : variants()) {
            if (variant.getSerializedName().equals(name)) {
                setVariant(variant);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", ANIMATION_BLEND_TICKS,
                state -> state.setAndContinue(state.isMoving() ? movingAnimation() : DefaultAnimations.IDLE)));
    }

    protected RawAnimation movingAnimation() {
        return DefaultAnimations.WALK;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }
}
