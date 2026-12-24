package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.TendLivestockGoal;
import io.github.mykytovych.furryworld.registry.ModTags;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.constant.DefaultAnimations;

/** A herder. He looks after farm animals and shares food with each player once per game day. */
public class DogEntity extends ResidentEntity<DogVariant> {
    private static final String FOOD_DAY_KEY = "FoodDay";
    private static final String FED_PLAYERS_KEY = "FedPlayers";
    private static final String ACTION_CONTROLLER = "action";
    private static final String INTERACT_ANIMATION = "interact";

    private long foodDay;
    /** Players who already got food on {@link #foodDay}. */
    private final Set<UUID> fedPlayers = new HashSet<>();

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
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        goalSelector.addGoal(2, new TendLivestockGoal(this, 0.9));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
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
        if (!level().isClientSide()) {
            shareFood(player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private void shareFood(Player player) {
        long today = level().getDayTime() / Level.TICKS_PER_DAY;
        if (today != foodDay) {
            foodDay = today;
            fedPlayers.clear();
        }
        getLookControl().setLookAt(player);
        if (fedPlayers.contains(player.getUUID())) {
            player.displayClientMessage(Component.translatable("message.furry_world.herder.come_tomorrow"), true);
            return;
        }
        BuiltInRegistries.ITEM.getRandomElementOf(ModTags.HERDER_FOOD, getRandom()).ifPresent(food -> {
            fedPlayers.add(player.getUUID());
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(food, ServerConfig.HERDER_FOOD_COUNT.get()));
            player.displayClientMessage(Component.translatable("message.furry_world.herder.shared_food"), true);
            playSound(SoundEvents.WOLF_PANT);
            playInteractAnimation();
        });
    }

    public void playInteractAnimation() {
        triggerAnim(ACTION_CONTROLLER, INTERACT_ANIMATION);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong(FOOD_DAY_KEY, foodDay);
        ListTag players = new ListTag();
        fedPlayers.forEach(id -> players.add(NbtUtils.createUUID(id)));
        tag.put(FED_PLAYERS_KEY, players);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        foodDay = tag.getLong(FOOD_DAY_KEY);
        fedPlayers.clear();
        tag.getList(FED_PLAYERS_KEY, Tag.TAG_INT_ARRAY).forEach(id -> fedPlayers.add(NbtUtils.loadUUID(id)));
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
