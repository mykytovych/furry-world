package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.ConfiguredOrePlacement;
import io.github.mykytovych.furryworld.worldgen.NearWaterOrePlacement;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ConfiguredOrePlacement>> CONFIGURED_ORE =
            TYPES.register("configured_ore", () -> () -> ConfiguredOrePlacement.CODEC);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<NearWaterOrePlacement>> NEAR_WATER_ORE =
            TYPES.register("near_water_ore", () -> () -> NearWaterOrePlacement.CODEC);

    private ModPlacementModifiers() {
    }
}
