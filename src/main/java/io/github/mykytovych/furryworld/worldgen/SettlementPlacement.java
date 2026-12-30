package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/** Spreads settlements over the world. */
public class SettlementPlacement extends ConfiguredSpreadPlacement {
    public static final MapCodec<SettlementPlacement> CODEC = RecordCodecBuilder.mapCodec(
            instance -> placementCodec(instance).apply(instance, SettlementPlacement::new));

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
    public StructurePlacementType<?> type() {
        return ModStructures.SETTLEMENT_PLACEMENT.get();
    }
}
