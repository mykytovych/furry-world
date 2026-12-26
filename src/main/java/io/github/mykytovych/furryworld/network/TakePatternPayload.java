package io.github.mykytovych.furryworld.network;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.item.FursuitPart;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** Asks the server for a fursuit pattern from the stand. */
public record TakePatternPayload(BlockPos stand, FursuitPart part) implements CustomPacketPayload {
    public static final Type<TakePatternPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "take_pattern"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TakePatternPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TakePatternPayload::stand,
            NeoForgeStreamCodecs.enumCodec(FursuitPart.class), TakePatternPayload::part,
            TakePatternPayload::new);

    @Override
    public Type<TakePatternPayload> type() {
        return TYPE;
    }
}
