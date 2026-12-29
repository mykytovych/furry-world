package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.FurryWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Tells players that the bed they have just placed belongs to a settlement, or what it still needs. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
final class SettlementGrowth {
    private SettlementGrowth() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBedPlaced(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getPlacedBlock().getBlock() instanceof BedBlock) {
            BlockPos head = event.getPos().relative(event.getPlacedBlock().getValue(BedBlock.FACING));
            // The game indexes the bed in a task of its own, which it adds after this event. So the first task only gets in line behind it.
            runLater(player.level().getServer(), () -> runLater(player.level().getServer(), () -> describeBed(player, head)));
        }
    }

    private static void runLater(MinecraftServer server, Runnable action) {
        server.schedule(new TickTask(server.getTickCount(), action));
    }

    private static void describeBed(ServerPlayer player, BlockPos bed) {
        ServerLevel level = player.level();
        BlockPos stand = Settlements.findContaining(level, bed).orElse(null);
        if (stand == null || !Settlements.isInhabited(level, stand)) {
            return;
        }
        if (SettlementSize.isUnderRoof(level, bed)) {
            int beds = Settlements.measureNow(level, stand).beds().size();
            player.sendOverlayMessage(Component.translatable("message.furry_world.bed.added", beds, Settlements.countResidents(level, stand)));
        } else {
            player.sendOverlayMessage(Component.translatable("message.furry_world.bed.no_roof"));
        }
    }
}
