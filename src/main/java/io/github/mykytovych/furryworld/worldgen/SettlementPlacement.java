package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

/** Spreads settlements over the world. */
public class SettlementPlacement extends ConfiguredSpreadPlacement {
    public static final MapCodec<SettlementPlacement> CODEC = RecordCodecBuilder.mapCodec(
            instance -> placementCodec(instance).apply(instance, SettlementPlacement::new));

    /** The game wants the codec of the vanilla class here. */
    @SuppressWarnings("unchecked")
    private static final MapCodec<RandomSpreadStructurePlacement> ERASED_CODEC =
            (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<? extends RandomSpreadStructurePlacement>) CODEC;

    public SettlementPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
            Optional<ExclusionZone> exclusionZone) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone);
    }

    @Override
    protected int configuredSpacing() {
        return ServerConfig.SETTLEMENT_SPACING.get();
    }

    @Override
    protected int configuredSeparation() {
        return ServerConfig.SETTLEMENT_SEPARATION.get();
    }

    @Override
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return ERASED_CODEC;
    }
}
