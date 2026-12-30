package io.github.mykytovych.furryworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.constant.DefaultAnimations;
import com.geckolib.util.GeckoLibUtil;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.BushAvoidingNavigation;
import io.github.mykytovych.furryworld.entity.ai.PlayTagGoal;
import io.github.mykytovych.furryworld.entity.ai.RaiseCubGoal;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A peaceful settlement resident with a few fur colors. He never despawns and stays near the stand of his settlement. */
public abstract class ResidentEntity<V extends Enum<V> & StringRepresentable> extends PathfinderMob implements GeoEntity, VariantMob<V> {
    private static final String VARIANT_KEY = "Variant";
    private static final String HOME_KEY = "Home";
    private static final int ANIMATION_BLEND_TICKS = 5;
    private static final String GROWTH_KEY = "GrowthTicks";
    private static final int HOME_SEARCH_INTERVAL = 200;
    private static final int TICKS_PER_SECOND = 20;
    private static final int LOST_CHECK_INTERVAL = 30 * TICKS_PER_SECOND;
    private static final int LOST_CHECKS = 2;
    private static final double LOST_DISTANCE = 2.0;
    /** This far below the stand he is not in a cellar anymore, but in a cave. */
    private static final int CAVE_DEPTH = 16;
    private static final int WAY_HOME_ACCURACY = 3;
    private static final int WAY_HOME_LENGTH = 160;
    private static final float WAY_HOME_SEARCH_MULTIPLIER = 16.0F;
    private static final int HOMECOMING_ATTEMPTS = 100;
    private static final int HOMECOMING_SPREAD = 8;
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
    /** Where he was when he last wondered if he is lost. */
    @Nullable
    private BlockPos lastPlace;
    private int lostChecks;
    protected final SmallTalk smallTalk = new SmallTalk(this);

    protected ResidentEntity(EntityType<? extends ResidentEntity<V>> type, Level level) {
        super(type, level);
        getNavigation().setCanOpenDoors(true);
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
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount % HOME_SEARCH_INTERVAL == 1) {
            if (home == null) {
                Settlements.findContaining(level, blockPosition()).ifPresent(this::settleAt);
            } else if (!isAwayFromHome()) {
                stayAtHome();
            }
        }
        if (home != null && !isAwayFromHome() && tickCount % LOST_CHECK_INTERVAL == 0) {
            // One failed search means little: he may be in the middle of a jump or in a crowd.
            lostChecks = isLost() ? lostChecks + 1 : 0;
            if (lostChecks >= LOST_CHECKS) {
                lostChecks = 0;
                teleportHome();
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
        setHomeTo(home, ServerConfig.SETTLEMENT_RADIUS.get());
    }

    /** Lets him walk everywhere in his settlement, which may have grown, but not farther. */
    protected void stayAtHome() {
        setHomeTo(home, Settlements.getSize((ServerLevel) level(), home).radius());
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

    /** Whether he has fallen into a cave or got stuck somewhere and there is no way back to the stand. */
    private boolean isLost() {
        BlockPos place = blockPosition();
        boolean moved = lastPlace == null || !lastPlace.closerThan(place, LOST_DISTANCE);
        lastPlace = place;
        boolean inCave = place.getY() < home.getY() - CAVE_DEPTH && !level().canSeeSky(place);
        if (moved && !inCave || getTarget() != null) {
            return false;
        }
        getNavigation().setMaxVisitedNodesMultiplier(WAY_HOME_SEARCH_MULTIPLIER);
        Path path = getNavigation().createPath(home, WAY_HOME_ACCURACY, WAY_HOME_LENGTH);
        getNavigation().resetMaxVisitedNodesMultiplier();
        return path == null || !path.canReach();
    }

    /** He disappears here and appears next to the stand. */
    protected void teleportHome() {
        ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 15, 0.3, 0.5, 0.3, 0.02);
        if (!teleportAround(home, HOMECOMING_SPREAD, HOMECOMING_ATTEMPTS)) {
            teleportTo(home.getX() + 0.5, home.getY() + 2.0, home.getZ() + 0.5);
        }
    }

    protected boolean teleportAround(BlockPos center, int spread, int attempts) {
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos pos = center.offset(Mth.nextInt(getRandom(), -spread, spread), Mth.nextInt(getRandom(), -2, 2), Mth.nextInt(getRandom(), -spread, spread));
            if (pos.distManhattan(center) >= 2 && WalkNodeEvaluator.getPathTypeStatic(this, pos) == PathType.WALKABLE
                    && level().noCollision(this, getBoundingBox().move(Vec3.atBottomCenterOf(pos).subtract(position())))) {
                getNavigation().stop();
                resetFallDistance();
                teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                return true;
            }
        }
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            getLookControl().setLookAt(player);
            serverPlayer.sendOverlayMessage(answer(serverPlayer));
        }
        return InteractionResult.SUCCESS;
    }

    /** What he says when a player talks to him. Some residents also do something for the player. */
    protected Component answer(ServerPlayer player) {
        return isBaby() ? smallTalk.hint(player, "message.furry_world.cub") : smallTalk.line(player);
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
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType,
            @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Util.getRandom(variants(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString(VARIANT_KEY, getVariant().getSerializedName());
        if (isBaby()) {
            output.putInt(GROWTH_KEY, growthTicks);
        }
        output.storeNullable(HOME_KEY, BlockPos.CODEC, home);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(HOME_KEY, BlockPos.CODEC).ifPresent(this::setHome);
        input.getInt(GROWTH_KEY).ifPresent(ticks -> {
            setBaby(true);
            growthTicks = ticks;
        });
        String name = input.getStringOr(VARIANT_KEY, "");
        for (V variant : variants()) {
            if (variant.getSerializedName().equals(name)) {
                setVariant(variant);
            }
        }
    }

    /** The game stops mobs from walking around when players are farther than 32 blocks, but life in a settlement goes on. */
    @Override
    public void checkDespawn() {
        super.checkDespawn();
        noActionTime = 0;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", ANIMATION_BLEND_TICKS,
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
