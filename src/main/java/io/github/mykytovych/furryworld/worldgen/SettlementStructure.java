package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** A settlement built from jigsaw pieces like a vanilla village, but only on dry and fairly flat ground. */
public class SettlementStructure extends Structure {
    public static final MapCodec<SettlementStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool)
    ).apply(instance, SettlementStructure::new));

    /** The square, then the streets, then the buildings. */
    private static final int MAX_DEPTH = 2;
    private static final int MAX_DISTANCE_FROM_CENTER = 80;
    private static final int GROUND_CHECK_RADIUS = 24;
    private static final int GROUND_CHECK_STEP = 16;

    private final Holder<StructureTemplatePool> startPool;

    public SettlementStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool) {
        super(settings);
        this.startPool = startPool;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos start = context.chunkPos().getWorldPosition();
        if (!isBiomeSuitable(context, start) || !isGroundSuitable(context, start)) {
            return Optional.empty();
        }
        return JigsawPlacement.addPieces(context, startPool, Optional.empty(), MAX_DEPTH, start, false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG), MAX_DISTANCE_FROM_CENTER, PoolAliasLookup.EMPTY,
                DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    /** The game checks the biome later anyway. Doing it first skips the slow ground check in most of the wrong places. */
    private static boolean isBiomeSuitable(GenerationContext context, BlockPos pos) {
        int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getX()),
                QuartPos.fromBlock(surface), QuartPos.fromBlock(pos.getZ()), context.randomState().sampler()));
    }

    private static boolean isGroundSuitable(GenerationContext context, BlockPos center) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -GROUND_CHECK_RADIUS; x <= GROUND_CHECK_RADIUS; x += GROUND_CHECK_STEP) {
            for (int z = -GROUND_CHECK_RADIUS; z <= GROUND_CHECK_RADIUS; z += GROUND_CHECK_STEP) {
                BlockPos pos = center.offset(x, 0, z);
                int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
                lowest = Math.min(lowest, surface);
                highest = Math.max(highest, surface);
                if (highest - lowest > ServerConfig.SETTLEMENT_MAX_HEIGHT_DIFFERENCE.get() || isWater(context, pos, surface)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isWater(GenerationContext context, BlockPos pos, int surface) {
        // The second height lookup is slow and only needed down at the sea level.
        return surface <= context.chunkGenerator().getSeaLevel()
                && getHeight(context, pos, Heightmap.Types.OCEAN_FLOOR_WG) < surface;
    }

    private static int getHeight(GenerationContext context, BlockPos pos, Heightmap.Types type) {
        return context.chunkGenerator().getBaseHeight(pos.getX(), pos.getZ(), type, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SETTLEMENT.get();
    }
}
