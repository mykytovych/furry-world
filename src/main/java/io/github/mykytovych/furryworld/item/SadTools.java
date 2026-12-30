package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.registry.ModEffects;
import io.github.mykytovych.furryworld.registry.ModTags;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What totonite tools do: the more worn, the faster, and when they are about to break, they cry. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class SadTools {
    private static final int TICKS_PER_SECOND = 20;

    private SadTools() {
    }

    @SubscribeEvent
    static void changeSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack tool = player.getMainHandItem();
        // 1.0 means the block is not meant for this tool.
        if (tool.is(ModTags.SAD_TOOLS) && tool.getDestroySpeed(event.getState()) > 1.0F) {
            event.setNewSpeed(event.getNewSpeed() * getSpeedMultiplier(player, tool));
        }
    }

    private static float getSpeedMultiplier(Player player, ItemStack tool) {
        if (!isCrying(tool)) {
            double sadness = getWear(tool) / ServerConfig.SAD_TOOL_CRYING_WEAR.get();
            return (float) (1.0 + ServerConfig.SAD_TOOL_SPEED_BONUS.get() * sadness);
        }
        if (!player.isEyeInFluid(FluidTags.WATER)) {
            return ServerConfig.SAD_TOOL_CRYING_LAND_SPEED.get().floatValue();
        }
        double multiplier = ServerConfig.SAD_TOOL_CRYING_WATER_SPEED.get();
        // The game has already slowed the player down for being underwater, and tears do not mind water.
        double slowdown = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
        return (float) (slowdown > 0.0 && slowdown < 1.0 ? multiplier / slowdown : multiplier);
    }

    public static boolean isCryingPickaxe(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) && stack.is(ModTags.SAD_TOOLS) && isCrying(stack);
    }

    private static boolean isCrying(ItemStack tool) {
        double threshold = ServerConfig.SAD_TOOL_CRYING_WEAR.get();
        return threshold < 1.0 && getWear(tool) >= threshold;
    }

    /** From 0 for a new tool to almost 1 for one that is about to break. */
    private static double getWear(ItemStack tool) {
        return tool.isDamageableItem() ? (double) tool.getDamageValue() / tool.getMaxDamage() : 0.0;
    }

    @SubscribeEvent
    static void noticeTears(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % TICKS_PER_SECOND == 0) {
            ItemStack tool = player.getMainHandItem();
            if (tool.is(ModTags.SAD_TOOLS) && isCrying(tool)) {
                ModTriggers.DEED.get().trigger(player, Deed.MAKE_TOOL_CRY);
            }
        }
    }

    @SubscribeEvent
    static void repair(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        int interval = ServerConfig.SAD_TOOL_REPAIR_INTERVAL.get() * TICKS_PER_SECOND;
        if (player.level().isClientSide() || interval == 0 || player.tickCount % interval != 0) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (tool.is(ModTags.SAD_TOOLS) && tool.isDamaged() && player.isInWaterOrRain()) {
            tool.setDamageValue(tool.getDamageValue() - 1);
        }
    }

    @SubscribeEvent
    static void sadden(LivingDamageEvent.Post event) {
        int duration = ServerConfig.SADNESS_DURATION.get() * TICKS_PER_SECOND;
        if (duration > 0 && event.getHealthDamage() > 0.0F && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().is(ModTags.SAD_TOOLS)) {
            event.getEntity().addEffect(new MobEffectInstance(ModEffects.SADNESS, duration), attacker);
        }
    }

    @SubscribeEvent
    static void describe(ItemTooltipEvent event) {
        ItemStack tool = event.getItemStack();
        if (!tool.is(ModTags.SAD_TOOLS) || !ServerConfig.SPEC.isLoaded()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        if (isCrying(tool)) {
            lines.add(describe("crying"));
        } else if (ServerConfig.SAD_TOOL_SPEED_BONUS.get() > 0.0) {
            lines.add(describe("speed"));
        }
        if (ServerConfig.SAD_TOOL_REPAIR_INTERVAL.get() > 0) {
            lines.add(describe("repair"));
        }
        if (ServerConfig.SADNESS_DURATION.get() > 0) {
            lines.add(describe("sadness"));
        }
        // Right below the name, above enchantments and attributes.
        event.getToolTip().addAll(1, lines);
    }

    private static Component describe(String feature) {
        return Component.translatable("tooltip.furry_world.sad_tool." + feature).withStyle(ChatFormatting.BLUE);
    }
}
