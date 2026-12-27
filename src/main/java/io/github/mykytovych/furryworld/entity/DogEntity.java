package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.FleeFromBarbarianGoal;
import io.github.mykytovych.furryworld.entity.ai.HideInBuildingGoal;
import io.github.mykytovych.furryworld.entity.ai.TendLivestockGoal;
import io.github.mykytovych.furryworld.registry.ModTags;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import io.github.mykytovych.furryworld.world.Settlements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.constant.DefaultAnimations;

/** A herder. He looks after farm animals and shares food once per game day with players his settlement knows. */
public class DogEntity extends ResidentEntity<DogVariant> {
    private static final String ACTION_CONTROLLER = "action";
    private static final String INTERACT_ANIMATION = "interact";

    public DogEntity(EntityType<? extends DogEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new FleeFromBarbarianGoal(this));
        goalSelector.addGoal(2, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new HideInBuildingGoal(this));
        goalSelector.addGoal(4, new TendLivestockGoal(this, 0.9));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    @Override
    protected DogVariant[] variants() {
        return DogVariant.values();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            shareFood(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private void shareFood(ServerPlayer player) {
        getLookControl().setLookAt(player);
        ServerLevel level = player.serverLevel();
        BlockPos stand = getHome();
        if (isBaby()) {
            player.displayClientMessage(Component.translatable("message.furry_world.cub"), true);
        } else if (stand == null) {
            player.displayClientMessage(Component.translatable("message.furry_world.herder.no_settlement"), true);
        } else if (ReputationLevel.of(Settlements.getReputation(level, stand, player.getUUID())).compareTo(ReputationLevel.ACQUAINTANCE) < 0) {
            player.displayClientMessage(Component.translatable("message.furry_world.herder.stranger", ReputationLevel.ACQUAINTANCE.minPoints()), true);
        } else if (!Settlements.takeDailyFood(level, stand, player.getUUID())) {
            player.displayClientMessage(Component.translatable("message.furry_world.herder.come_tomorrow"), true);
        } else {
            BuiltInRegistries.ITEM.getRandomElementOf(ModTags.HERDER_FOOD, getRandom()).ifPresent(food ->
                    ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(food, ServerConfig.HERDER_FOOD_COUNT.get())));
            player.displayClientMessage(Component.translatable("message.furry_world.herder.shared_food"), true);
            playSound(SoundEvents.WOLF_PANT);
            playInteractAnimation();
        }
    }

    public void playInteractAnimation() {
        triggerAnim(ACTION_CONTROLLER, INTERACT_ANIMATION);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_AMBIENT;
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
        super.registerControllers(controllers);
        controllers.add(new AnimationController<>(this, ACTION_CONTROLLER, 0, state -> PlayState.STOP)
                .triggerableAnim(INTERACT_ANIMATION, DefaultAnimations.INTERACT));
    }
}
