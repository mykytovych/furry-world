package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModBiomeModifiers;
import io.github.mykytovych.furryworld.registry.ModEntities;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/** Adds barbarian wolves to biomes with the weight and pack size from the config. */
public record WolfSpawnsBiomeModifier(HolderSet<Biome> biomes) implements BiomeModifier {
    public static final MapCodec<WolfSpawnsBiomeModifier> CODEC =
            Biome.LIST_CODEC.fieldOf("biomes").xmap(WolfSpawnsBiomeModifier::new, WolfSpawnsBiomeModifier::biomes);

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        int weight = ServerConfig.WOLF_SPAWN_WEIGHT.get();
        // Peaceful places such as mushroom fields stay free of wolves.
        if (phase != Phase.ADD || weight == 0 || !biomes.contains(biome) || biome.is(Tags.Biomes.NO_DEFAULT_MONSTERS)) {
            return;
        }
        int first = ServerConfig.WOLF_MIN_PACK_SIZE.get();
        int second = ServerConfig.WOLF_MAX_PACK_SIZE.get();
        EntityType<?> wolf = ModEntities.WOLF.get();
        builder.getMobSpawnSettings().addSpawn(wolf.getCategory(),
                new MobSpawnSettings.SpawnerData(wolf, weight, Math.min(first, second), Math.max(first, second)));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModBiomeModifiers.WOLF_SPAWNS.get();
    }
}
