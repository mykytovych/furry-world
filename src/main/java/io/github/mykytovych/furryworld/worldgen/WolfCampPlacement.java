package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

/** Spreads wolf camps over the world, but keeps them away from the places of others. */
public class WolfCampPlacement extends ConfiguredSpreadPlacement {
    public static final MapCodec<WolfCampPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> placementCodec(instance)
            .and(RegistryCodecs.holderSet(Registries.STRUCTURE_SET).fieldOf("avoids").forGetter(placement -> placement.avoided))
            .apply(instance, WolfCampPlacement::new));

    /** The game wants the codec of the vanilla class here. */
    @SuppressWarnings("unchecked")
    private static final MapCodec<RandomSpreadStructurePlacement> ERASED_CODEC =
            (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<? extends RandomSpreadStructurePlacement>) CODEC;

    private final HolderSet<StructureSet> avoided;

    public WolfCampPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
            Optional<ExclusionZone> exclusionZone, HolderSet<StructureSet> avoided) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
        this.avoided = avoided;
    }

    /** The vanilla exclusion zone knows only one kind of neighbors. */
    @Override
    public boolean applyInteractionsWithOtherStructures(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
        int distance = ServerConfig.WOLF_CAMP_AVOIDED_DISTANCE.get();
        return super.applyInteractionsWithOtherStructures(state, chunkX, chunkZ)
                && avoided.stream().noneMatch(set -> state.hasStructureChunkInRange(set, chunkX, chunkZ, distance));
    }

    @Override
    protected int configuredSpacing() {
        return ServerConfig.WOLF_CAMP_SPACING.get();
    }

    @Override
    protected int configuredSeparation() {
        return ServerConfig.WOLF_CAMP_SEPARATION.get();
    }

    @Override
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return ERASED_CODEC;
    }
}
