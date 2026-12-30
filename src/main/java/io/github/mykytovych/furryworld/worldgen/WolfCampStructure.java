package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** Tents of barbarian wolves around a fire. */
public class WolfCampStructure extends Structure {
    public static final MapCodec<WolfCampStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool)
    ).apply(instance, WolfCampStructure::new));

    /** The fire, then everything around it. */
    private static final int MAX_DEPTH = 1;
    private static final int MAX_DISTANCE_FROM_CENTER = 48;
    private static final int GROUND_CHECK_RADIUS = 16;
    private static final int GROUND_CHECK_STEP = 8;

    private final Holder<StructureTemplatePool> startPool;

    public WolfCampStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool) {
        super(settings);
        this.startPool = startPool;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos start = context.chunkPos().getWorldPosition();
        if (!StructureGround.isBiomeSuitable(context, start) || !StructureGround.isDryAndFlat(context, start, GROUND_CHECK_RADIUS,
                GROUND_CHECK_STEP, ServerConfig.WOLF_CAMP_MAX_HEIGHT_DIFFERENCE.get())) {
            return Optional.empty();
        }
        return JigsawPlacement.addPieces(context, startPool, Optional.empty(), MAX_DEPTH, start, false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG), new JigsawStructure.MaxDistance(MAX_DISTANCE_FROM_CENTER), PoolAliasLookup.EMPTY,
                DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.WOLF_CAMP.get();
    }
}
