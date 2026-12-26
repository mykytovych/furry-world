package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Uwunite tools slowly heal the player who holds them in the main hand. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class HealingTools {
    private static final int TICKS_PER_SECOND = 20;

    private HealingTools() {
    }

    @SubscribeEvent
    static void heal(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        int interval = ServerConfig.UWUNITE_HEALING_INTERVAL.get() * TICKS_PER_SECOND;
        if (!player.level().isClientSide() && interval > 0 && player.tickCount % interval == 0
                && player.isAlive() && player.getMainHandItem().is(ModTags.HEALING_TOOLS)) {
            player.heal(1.0F);
        }
    }

    @SubscribeEvent
    static void describe(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModTags.HEALING_TOOLS) && ServerConfig.SPEC.isLoaded() && ServerConfig.UWUNITE_HEALING_INTERVAL.get() > 0) {
            // Right below the name, above enchantments and attributes.
            event.getToolTip().add(1, Component.translatable("tooltip.furry_world.healing_tool").withStyle(ChatFormatting.BLUE));
        }
    }
}
