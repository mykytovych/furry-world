package io.github.mykytovych.furryworld.network;

import io.github.mykytovych.furryworld.FurryWorld;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Asks the server to hand over the items of a request. */
public record CompleteRequestPayload(BlockPos stand, long day, int index) implements CustomPacketPayload {
    public static final Type<CompleteRequestPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "complete_request"));
    public static final StreamCodec<ByteBuf, CompleteRequestPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CompleteRequestPayload::stand,
            ByteBufCodecs.VAR_LONG, CompleteRequestPayload::day,
            ByteBufCodecs.VAR_INT, CompleteRequestPayload::index,
            CompleteRequestPayload::new);

    @Override
    public Type<CompleteRequestPayload> type() {
        return TYPE;
    }
}
