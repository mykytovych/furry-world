package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.entity.ai.FleeFromBarbarianGoal;
import io.github.mykytovych.furryworld.entity.ai.HideInBuildingGoal;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import io.github.mykytovych.furryworld.world.SettlementGift;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.constant.DefaultAnimations;

/** A resident with a job. Once per game day he shares what he has made with every player his settlement knows. */
public abstract class SharingResidentEntity<V extends Enum<V> & StringRepresentable> extends ResidentEntity<V> {
    private static final String ACTION_CONTROLLER = "action";
    private static final String INTERACT_ANIMATION = "interact";

    protected SharingResidentEntity(EntityType<? extends SharingResidentEntity<V>> type, Level level) {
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
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    protected abstract SettlementGift gift();

    protected abstract List<ItemStack> createGift(ServerLevel level);

    /** Rolls a gift from a loot table, so that data packs can change it. */
    protected List<ItemStack> rollGift(ServerLevel level, ResourceKey<LootTable> table) {
        return level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, position())
                .withParameter(LootContextParams.THIS_ENTITY, this)
                .create(LootContextParamSets.GIFT));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            getLookControl().setLookAt(player);
            serverPlayer.displayClientMessage(share(serverPlayer), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    /** Gives the player his gift, if they may have one, and returns what he says. */
    private Component share(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos stand = getHome();
        if (isBaby()) {
            return Component.translatable("message.furry_world.cub");
        }
        if (stand == null) {
            return Component.translatable("message.furry_world.gift.no_settlement");
        }
        if (ReputationLevel.of(Settlements.getReputation(level, stand, player.getUUID())).compareTo(ReputationLevel.ACQUAINTANCE) < 0) {
            return Component.translatable("message.furry_world.gift.stranger", ReputationLevel.ACQUAINTANCE.minPoints());
        }
        if (!Settlements.takeDailyGift(level, stand, player.getUUID(), gift())) {
            return Component.translatable("message.furry_world.gift.come_tomorrow." + gift().getSerializedName());
        }
        createGift(level).forEach(stack -> ItemHandlerHelper.giveItemToPlayer(player, stack));
        ModTriggers.DEED.get().trigger(player, gift().deed());
        playAmbientSound();
        playInteractAnimation();
        return Component.translatable("message.furry_world.gift." + gift().getSerializedName());
    }

    public void playInteractAnimation() {
        triggerAnim(ACTION_CONTROLLER, INTERACT_ANIMATION);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(new AnimationController<>(this, ACTION_CONTROLLER, 0, state -> PlayState.STOP)
                .triggerableAnim(INTERACT_ANIMATION, DefaultAnimations.INTERACT));
    }
}
