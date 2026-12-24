package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.OwoniteOrePlacement;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<OwoniteOrePlacement>> OWONITE_ORE =
            TYPES.register("owonite_ore", () -> () -> OwoniteOrePlacement.CODEC);

    private ModPlacementModifiers() {
    }
}
