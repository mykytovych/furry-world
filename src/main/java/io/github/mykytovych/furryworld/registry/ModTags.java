package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    /** Animals that herders look after. */
    public static final TagKey<EntityType<?>> LIVESTOCK = TagKey.create(Registries.ENTITY_TYPE, id("livestock"));
    /** Food that herders share with players. */
    public static final TagKey<Item> HERDER_FOOD = TagKey.create(Registries.ITEM, id("herder_food"));
    /** Tools that slowly heal the player who holds them. */
    public static final TagKey<Item> HEALING_TOOLS = TagKey.create(Registries.ITEM, id("healing_tools"));
    /** Tools that get faster as they wear out, cry when they are about to break and sadden enemies. */
    public static final TagKey<Item> SAD_TOOLS = TagKey.create(Registries.ITEM, id("sad_tools"));

    /** Blocks in a settlement that anybody may break without upsetting its residents. */
    public static final TagKey<Block> SETTLEMENT_GROUND = TagKey.create(Registries.BLOCK, id("settlement_ground"));

    public static final TagKey<Item> OWONITE_GEMS = gems("owonite");
    public static final TagKey<Item> UWUNITE_GEMS = gems("uwunite");
    public static final TagKey<Item> TOTONITE_GEMS = gems("totonite");

    private ModTags() {
    }

    /** The tags for gems are shared between mods. */
    private static TagKey<Item> gems(String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "gems/" + name));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, path);
    }
}
