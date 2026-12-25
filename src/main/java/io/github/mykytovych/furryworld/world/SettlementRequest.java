package io.github.mykytovych.furryworld.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.FurryWorld;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/**
 * Something residents may ask players to bring. Loaded from data packs.
 *
 * @param asker the resident who needs the items
 */
public record SettlementRequest(Item item, int minCount, int maxCount, EntityType<?> asker) {
    public static final ResourceKey<Registry<SettlementRequest>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "settlement_request"));

    public static final Codec<SettlementRequest> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(SettlementRequest::item),
            Codec.intRange(1, 1024).fieldOf("min_count").forGetter(SettlementRequest::minCount),
            Codec.intRange(1, 1024).fieldOf("max_count").forGetter(SettlementRequest::maxCount),
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("asker").forGetter(SettlementRequest::asker)
    ).apply(instance, SettlementRequest::new));
}
