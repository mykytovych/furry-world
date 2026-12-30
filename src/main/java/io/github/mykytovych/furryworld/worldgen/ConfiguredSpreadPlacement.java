package io.github.mykytovych.furryworld.worldgen;

import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

/** The vanilla random spread, but the distances come from the config. */
abstract class ConfiguredSpreadPlacement extends RandomSpreadStructurePlacement {
    protected ConfiguredSpreadPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
            Optional<ExclusionZone> exclusionZone) {
        // The spacing and separation given here are never used, see the overrides below.
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, 1, 0, RandomSpreadType.LINEAR);
    }

    protected abstract int configuredSpacing();

    protected abstract int configuredSeparation();

    @Override
    public int spacing() {
        return configuredSpacing();
    }

    @Override
    public int separation() {
        return Math.min(configuredSeparation(), spacing() - 1);
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int chunkX, int chunkZ) {
        return new RandomSpreadStructurePlacement(spacing(), separation(), spreadType(), salt())
                .getPotentialStructureChunk(seed, chunkX, chunkZ);
    }
}
