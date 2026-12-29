package io.github.mykytovych.furryworld.registry;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.ConfiguredOrePlacement;
import io.github.mykytovych.furryworld.worldgen.NearWaterOrePlacement;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPlacementModifiers {
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<ConfiguredOrePlacement>> CONFIGURED_ORE =
            TYPES.register("configured_ore", () -> ConfiguredOrePlacement.CODEC);

    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<NearWaterOrePlacement>> NEAR_WATER_ORE =
            TYPES.register("near_water_ore", () -> NearWaterOrePlacement.CODEC);

    private ModPlacementModifiers() {
    }
}
