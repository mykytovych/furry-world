package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.entity.ai.BushAvoidingNavigation;
import io.github.mykytovych.furryworld.entity.ai.DetectionTargetGoal;
import io.github.mykytovych.furryworld.entity.ai.RaidSettlementGoal;
import io.github.mykytovych.furryworld.item.FursuitItem;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.SettlementRaids;
import io.github.mykytovych.furryworld.world.Settlements;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A barbarian. He roams the surface at night in small packs and attacks players and residents on sight. */
public class WolfEntity extends Monster implements GeoEntity, VariantHolder<WolfVariant> {
    private static final String VARIANT_KEY = "Variant";
    private static final String RAID_TARGET_KEY = "RaidTarget";
    private static final String CAMP_KEY = "Camp";
    /** Raiders carry more than wolves that just wander around. */
    private static final ResourceKey<LootTable> RAIDER_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "entities/wolf_raider"));
    private static final int RAID_CHECK_INTERVAL = 40;
    private static final int MEETING_CHECK_INTERVAL = 20;
    private static final double MEETING_DISTANCE = 4.0;
    private static final String ATTACK_CONTROLLER = "attack";
    private static final String SWING_ANIMATION = "swing";
    private static final int ANIMATION_BLEND_TICKS = 5;
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(WolfEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    /** The stand of the settlement he raids, or null if he is on his own. */
    @Nullable
    private BlockPos raidTarget;

    /** His place in a camp, or null if he has no camp. */
    @Nullable
    private BlockPos camp;

    public WolfEntity(EntityType<? extends WolfEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27);
    }

    /** Like other monsters he needs darkness, but he stays out of caves and away from settlements. */
    public static boolean checkSpawnRules(EntityType<WolfEntity> type, ServerLevelAccessor level, MobSpawnType spawnType,
            BlockPos pos, RandomSource random) {
        return pos.getY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ())
                && checkMonsterSpawnRules(type, level, spawnType, pos, random)
                && Settlements.findNearest(level.getLevel(), pos, ServerConfig.WOLF_SETTLEMENT_DISTANCE.get()).isEmpty()
                && Settlements.findContaining(level.getLevel(), pos).isEmpty();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new BushAvoidingNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(2, new RaidSettlementGoal(this));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new DetectionTargetGoal<>(this, Player.class, player -> !FursuitItem.isWearingFullSuit(player)));
        targetSelector.addGoal(3, new DetectionTargetGoal<>(this, BearEntity.class, bear -> !bear.isBaby()));
        targetSelector.addGoal(4, new DetectionTargetGoal<>(this, ResidentEntity.class, null));
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide()) {
            getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(ServerConfig.WOLF_DETECTION_RADIUS.get());
            if (camp != null) {
                restrictTo(camp, ServerConfig.WOLF_CAMP_RADIUS.get());
            }
        }
    }

    @Nullable
    public BlockPos getRaidTarget() {
        return raidTarget;
    }

    public void setRaidTarget(@Nullable BlockPos raidTarget) {
        this.raidTarget = raidTarget;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (raidTarget != null && tickCount % RAID_CHECK_INTERVAL == 0 && !SettlementRaids.isActive((ServerLevel) level(), raidTarget)) {
            raidTarget = null;
        }
        if (tickCount % MEETING_CHECK_INTERVAL == 0) {
            ((ServerLevel) level()).getPlayers(this::isCalmAbout).forEach(player -> ModTriggers.DEED.get().trigger(player, Deed.MEET_CALM_WOLF));
        }
    }

    /** Whether the player stands right in front of him and only the fursuit stops him from attacking. */
    private boolean isCalmAbout(ServerPlayer player) {
        return closerThan(player, MEETING_DISTANCE) && FursuitItem.isWearingFullSuit(player) && !player.isCreative() && !player.isSpectator()
                && getTarget() != player && getLastHurtByMob() != player && hasLineOfSight(player);
    }

    @Nullable
    public BlockPos getCamp() {
        return camp;
    }

    private boolean isWanderer() {
        return raidTarget == null && camp == null;
    }

    /** Raiders and wolves of a camp do not disappear when players are far away. */
    @Override
    public boolean requiresCustomPersistence() {
        return !isWanderer() || super.requiresCustomPersistence();
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return raidTarget != null ? RAIDER_LOOT_TABLE : super.getDefaultLootTable();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return isWanderer() && super.canUsePortal(allowPassengers);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (raidTarget != null && reason.shouldDestroy() && level() instanceof ServerLevel serverLevel) {
            SettlementRaids.removeWolf(serverLevel, raidTarget, getUUID());
        }
    }

    /** He does not jump into caves after his victims, or the raid would never end. */
    @Override
    public int getMaxFallDistance() {
        return getComfortableFallDistance(0.0F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        triggerAnim(ATTACK_CONTROLLER, SWING_ANIMATION);
        return super.doHurtTarget(target);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, WolfVariant.GRAY.ordinal());
    }

    @Override
    public WolfVariant getVariant() {
        return WolfVariant.byId(entityData.get(VARIANT));
    }

    @Override
    public void setVariant(WolfVariant variant) {
        entityData.set(VARIANT, variant.ordinal());
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData) {
        setVariant(Util.getRandom(WolfVariant.values(), level.getRandom()));
        if (spawnType == MobSpawnType.STRUCTURE) {
            camp = blockPosition();
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(VARIANT_KEY, getVariant().getSerializedName());
        if (raidTarget != null) {
            tag.put(RAID_TARGET_KEY, NbtUtils.writeBlockPos(raidTarget));
        }
        if (camp != null) {
            tag.put(CAMP_KEY, NbtUtils.writeBlockPos(camp));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        raidTarget = NbtUtils.readBlockPos(tag, RAID_TARGET_KEY).orElse(null);
        camp = NbtUtils.readBlockPos(tag, CAMP_KEY).orElse(null);
        if (tag.contains(VARIANT_KEY)) {
            WolfVariant.CODEC.parse(NbtOps.INSTANCE, tag.get(VARIANT_KEY)).result().ifPresent(this::setVariant);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", ANIMATION_BLEND_TICKS,
                state -> state.setAndContinue(movementAnimation(state))));
        controllers.add(new AnimationController<>(this, ATTACK_CONTROLLER, 0, state -> PlayState.STOP)
                .triggerableAnim(SWING_ANIMATION, DefaultAnimations.ATTACK_SWING));
    }

    private RawAnimation movementAnimation(AnimationState<WolfEntity> state) {
        if (!state.isMoving()) {
            return DefaultAnimations.IDLE;
        }
        return isAggressive() ? DefaultAnimations.RUN : DefaultAnimations.WALK;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }
}
