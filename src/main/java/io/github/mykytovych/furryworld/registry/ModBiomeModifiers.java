package io.github.mykytovych.furryworld.registry;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.WolfSpawnsBiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModBiomeModifiers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, FurryWorld.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<WolfSpawnsBiomeModifier>> WOLF_SPAWNS =
            SERIALIZERS.register("wolf_spawns", () -> WolfSpawnsBiomeModifier.CODEC);

    private ModBiomeModifiers() {
    }
}
