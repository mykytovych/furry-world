package io.github.mykytovych.furryworld.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.world.Settlements;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** {@code /furry_world reputation <points>} sets the reputation of an operator in the nearest settlement. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class FurryWorldCommand {
    private static final int SEARCH_RADIUS = 128;
    private static final SimpleCommandExceptionType NO_SETTLEMENT =
            new SimpleCommandExceptionType(Component.translatable("commands.furry_world.reputation.no_settlement"));

    private FurryWorldCommand() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(FurryWorld.MOD_ID)
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reputation")
                        .then(Commands.argument("points", IntegerArgumentType.integer(-1000, 1000))
                                .executes(FurryWorldCommand::setReputation))));
    }

    private static int setReputation(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int points = IntegerArgumentType.getInteger(context, "points");
        BlockPos stand = Settlements.findNearest(player.serverLevel(), player.blockPosition(), SEARCH_RADIUS)
                .orElseThrow(NO_SETTLEMENT::create);
        Settlements.changeReputation(player, stand, points - Settlements.getReputation(player.serverLevel(), stand, player.getUUID()));
        context.getSource().sendSuccess(() -> Component.translatable("commands.furry_world.reputation.set", points), true);
        return points;
    }
}
