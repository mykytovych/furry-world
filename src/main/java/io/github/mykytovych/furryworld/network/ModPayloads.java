package io.github.mykytovych.furryworld.network;

import io.github.mykytovych.furryworld.client.StandScreen;
import io.github.mykytovych.furryworld.world.SettlementRequests;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModPayloads {
    private static final String VERSION = "1";

    private ModPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToClient(StandPayload.TYPE, StandPayload.STREAM_CODEC, (payload, context) -> StandScreen.receive(payload));
        registrar.playToServer(CompleteRequestPayload.TYPE, CompleteRequestPayload.STREAM_CODEC, (payload, context) ->
                SettlementRequests.complete((ServerPlayer) context.player(), payload.stand(), payload.day(), payload.index()));
        registrar.playToServer(TakePatternPayload.TYPE, TakePatternPayload.STREAM_CODEC, (payload, context) ->
                SettlementRequests.takePattern((ServerPlayer) context.player(), payload.stand(), payload.part()));
    }
}
