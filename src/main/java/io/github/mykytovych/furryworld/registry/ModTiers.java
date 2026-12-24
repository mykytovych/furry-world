package io.github.mykytovych.furryworld.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public final class ModTiers {
    /** Slightly better than iron, weaker than diamond. Mines the same blocks as iron. */
    public static final Tier OWONITE = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 6.5F, 2.5F, 14, () -> Ingredient.of(ModItems.OWONITE));

    private ModTiers() {
    }
}
