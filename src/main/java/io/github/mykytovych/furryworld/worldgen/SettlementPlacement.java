package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

/** The vanilla random spread, but the distances between settlements come from the config. */
public class SettlementPlacement extends RandomSpreadStructurePlacement {
    public static final MapCodec<SettlementPlacement> CODEC = RecordCodecBuilder.mapCodec(
            instance -> placementCodec(instance).apply(instance, SettlementPlacement::new));

    /** The game wants the codec of the vanilla class here. */
    @SuppressWarnings("unchecked")
    private static final MapCodec<RandomSpreadStructurePlacement> ERASED_CODEC =
            (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<? extends RandomSpreadStructurePlacement>) CODEC;

    public SettlementPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
            Optional<ExclusionZone> exclusionZone) {
        // The spacing and separation given here are never used, see the overrides below.
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, 1, 0, RandomSpreadType.LINEAR);
    }

    @Override
    public int spacing() {
        return ServerConfig.SETTLEMENT_SPACING.get();
    }

    @Override
    public int separation() {
        return Math.min(ServerConfig.SETTLEMENT_SEPARATION.get(), spacing() - 1);
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int chunkX, int chunkZ) {
        return new RandomSpreadStructurePlacement(spacing(), separation(), spreadType(), salt())
                .getPotentialStructureChunk(seed, chunkX, chunkZ);
    }

    @Override
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return ERASED_CODEC;
    }
}
