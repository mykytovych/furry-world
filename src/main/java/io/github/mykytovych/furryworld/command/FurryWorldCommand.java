package io.github.mykytovych.furryworld.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.entity.ai.RaiseCubGoal;
import io.github.mykytovych.furryworld.world.SettlementRaids;
import io.github.mykytovych.furryworld.world.Settlements;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Commands for operators. {@code /furry_world reputation <points>} sets their reputation in the nearest settlement,
 * {@code /furry_world raid} sends barbarians there
 * and {@code /furry_world cub} brings a cub into a free bed at once.
 */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class FurryWorldCommand {
    private static final int SEARCH_RADIUS = 128;
    private static final SimpleCommandExceptionType NO_SETTLEMENT =
            new SimpleCommandExceptionType(Component.translatable("commands.furry_world.no_settlement"));
    private static final SimpleCommandExceptionType RAID_FAILED =
            new SimpleCommandExceptionType(Component.translatable("commands.furry_world.raid.failed"));
    private static final SimpleCommandExceptionType NO_ROOM =
            new SimpleCommandExceptionType(Component.translatable("commands.furry_world.cub.failed"));

    private FurryWorldCommand() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(FurryWorld.MOD_ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reputation")
                        .then(Commands.argument("points", IntegerArgument.integer(-1000, 1000))
                                .executes(FurryWorldCommand::setReputation)))
                .then(Commands.literal("raid").executes(FurryWorldCommand::startRaid))
                .then(Commands.literal("cub").executes(FurryWorldCommand::bringCub)));
    }

    private static int setReputation(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int points = IntegerArgument.getInteger(context, "points");
        BlockPos stand = findSettlement(player);
        Settlements.setReputation(player, stand, points);
        context.getSource().sendSuccess(() -> Component.translatable("commands.furry_world.reputation.set", points), true);
        return points;
    }

    private static int startRaid(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        if (!SettlementRaids.start(player.level(), findSettlement(player))) {
            throw RAID_FAILED.create();
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.furry_world.raid.started"), true);
        return 1;
    }

    private static int bringCub(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        BlockPos stand = findSettlement(player);
        if (!Settlements.hasRoom(player.level(), stand) || !RaiseCubGoal.bearCub(player.level(), player.blockPosition(), stand)) {
            throw NO_ROOM.create();
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.furry_world.cub.born"), true);
        return 1;
    }

    private static BlockPos findSettlement(ServerPlayer player) throws CommandSyntaxException {
        return Settlements.findNearest(player.level(), player.blockPosition(), SEARCH_RADIUS).orElseThrow(NO_SETTLEMENT::create);
    }
}
