package io.github.mykytovych.furryworld.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public final class ModTiers {
    /** Slightly better than iron, weaker than diamond. Mines the same blocks as iron. */
    public static final ToolMaterial OWONITE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 6.5F, 2.5F, 14, ModTags.OWONITE_GEMS);

    /** Between diamond and netherite. Mines the same blocks as diamond. */
    public static final ToolMaterial UWUNITE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 8.5F, 3.5F, 12, ModTags.UWUNITE_GEMS);

    /** Better gold: very fast, easy to enchant and very fragile, but mines the same blocks as stone. */
    public static final ToolMaterial TOTONITE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 40, 14.0F, 1.0F, 26, ModTags.TOTONITE_GEMS);

    private ModTiers() {
    }
}
