package io.github.mykytovych.furryworld.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Looks at the land before a structure is generated there. */
final class StructureGround {
    private StructureGround() {
    }

    /** The game checks the biome later anyway. Doing it first skips the slow ground check in most of the wrong places. */
    static boolean isBiomeSuitable(Structure.GenerationContext context, BlockPos pos) {
        int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getX()),
                QuartPos.fromBlock(surface), QuartPos.fromBlock(pos.getZ()), context.randomState().sampler()));
    }

    /** Whether the land is dry and fairly flat. It looks at a square with the center in the middle, only every few blocks. */
    static boolean isDryAndFlat(Structure.GenerationContext context, BlockPos center, int radius, int step, int maxHeightDifference) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -radius; x <= radius; x += step) {
            for (int z = -radius; z <= radius; z += step) {
                BlockPos pos = center.offset(x, 0, z);
                int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
                lowest = Math.min(lowest, surface);
                highest = Math.max(highest, surface);
                if (highest - lowest > maxHeightDifference || isWater(context, pos, surface)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isWater(Structure.GenerationContext context, BlockPos pos, int surface) {
        // The second height lookup is slow and only needed down at the sea level.
        return surface <= context.chunkGenerator().getSeaLevel()
                && getHeight(context, pos, Heightmap.Types.OCEAN_FLOOR_WG) < surface;
    }

    private static int getHeight(Structure.GenerationContext context, BlockPos pos, Heightmap.Types type) {
        return context.chunkGenerator().getBaseHeight(pos.getX(), pos.getZ(), type, context.heightAccessor(), context.randomState());
    }
}
