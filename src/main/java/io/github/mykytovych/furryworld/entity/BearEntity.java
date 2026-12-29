package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.DetectionTargetGoal;
import io.github.mykytovych.furryworld.entity.ai.FleeFromBarbarianGoal;
import io.github.mykytovych.furryworld.entity.ai.HideInBuildingGoal;
import io.github.mykytovych.furryworld.entity.ai.HuntRaidersGoal;
import io.github.mykytovych.furryworld.world.Settlements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;

/**
 * A guardian. He attacks barbarians and other hostile mobs that come to his settlement, as well as
 * players with a bad reputation, and fights back when he is hurt.
 */
public class BearEntity extends ResidentEntity<BearVariant> {
    private static final String ATTACK_CONTROLLER = "attack";
    private static final String SWING_ANIMATION = "swing";

    public BearEntity(EntityType<? extends BearEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        // Until he grows up, he runs and hides like the others.
        goalSelector.addGoal(1, new FleeFromBarbarianGoal(this));
        goalSelector.addGoal(2, new PanicGoal(this, 1.4) {
            @Override
            protected boolean shouldPanic() {
                return isTimid() && super.shouldPanic();
            }
        });
        goalSelector.addGoal(3, new HideInBuildingGoal(this));
        goalSelector.addGoal(4, new HuntRaidersGoal(this, 0.9));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.65));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new DetectionTargetGoal<>(this, Player.class, this::isEnemyOfSettlement));
        targetSelector.addGoal(3, new DetectionTargetGoal<>(this, Mob.class,
                target -> target instanceof Enemy && isWithinRestriction(target.blockPosition())));
    }

    @Override
    public boolean isTimid() {
        return isBaby();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !isBaby() && super.canAttack(target);
    }

    private boolean isEnemyOfSettlement(LivingEntity player) {
        return getHome() != null && isWithinRestriction(player.blockPosition())
                && Settlements.getReputation((ServerLevel) level(), getHome(), player.getUUID()) < 0;
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide()) {
            getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(ServerConfig.GUARDIAN_DETECTION_RADIUS.get());
        }
    }

    /** Like the iron golem, he leaves creepers alone, so that they do not blow up the settlement. */
    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type != EntityType.CREEPER && super.canAttackType(type);
    }

    /** A guardian who jumps into a cave after a barbarian cannot come back, so he only takes small drops, even in a fight. */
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
    protected BearVariant[] variants() {
        return BearVariant.values();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(new AnimationController<>(this, ATTACK_CONTROLLER, 0, state -> PlayState.STOP)
                .triggerableAnim(SWING_ANIMATION, DefaultAnimations.ATTACK_SWING));
    }

    @Override
    protected RawAnimation movingAnimation() {
        return isAggressive() ? DefaultAnimations.RUN : DefaultAnimations.WALK;
    }
}
