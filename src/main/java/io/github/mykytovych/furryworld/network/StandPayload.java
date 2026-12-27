package io.github.mykytovych.furryworld.network;

import io.github.mykytovych.furryworld.FurryWorld;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * Tells the client what is on a settlement stand.
 *
 * @param open whether to open the screen or only to update it if it is still open
 * @param day  the game day of the requests
 */
public record StandPayload(BlockPos stand, boolean open, long day, int reputation, Population population, List<Request> requests) implements CustomPacketPayload {
    public static final Type<StandPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "stand"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StandPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, StandPayload::stand,
            ByteBufCodecs.BOOL, StandPayload::open,
            ByteBufCodecs.VAR_LONG, StandPayload::day,
            ByteBufCodecs.VAR_INT, StandPayload::reputation,
            Population.STREAM_CODEC, StandPayload::population,
            Request.STREAM_CODEC.apply(ByteBufCodecs.list()), StandPayload::requests,
            StandPayload::new);

    @Override
    public Type<StandPayload> type() {
        return TYPE;
    }

    /** @param inhabited whether anybody lives there. The residents of a settlement that has just been found may not be counted yet. */
    public record Population(boolean inhabited, int residents, int beds) {
        private static final StreamCodec<ByteBuf, Population> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Population::inhabited,
                ByteBufCodecs.VAR_INT, Population::residents,
                ByteBufCodecs.VAR_INT, Population::beds,
                Population::new);
    }

    /** @param asker the name of the resident who needs the items */
    public record Request(Holder<Item> item, int count, Component asker, boolean completed) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.holderRegistry(Registries.ITEM), Request::item,
                ByteBufCodecs.VAR_INT, Request::count,
                ComponentSerialization.STREAM_CODEC, Request::asker,
                ByteBufCodecs.BOOL, Request::completed,
                Request::new);
    }
}
