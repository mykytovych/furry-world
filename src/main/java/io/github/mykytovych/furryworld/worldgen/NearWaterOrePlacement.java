package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModPlacementModifiers;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** Picks vein positions next to any water, at any height from the bottom of the world to the surface. */
public final class NearWaterOrePlacement extends PlacementModifier {
    public static final NearWaterOrePlacement INSTANCE = new NearWaterOrePlacement();
    public static final MapCodec<NearWaterOrePlacement> CODEC = MapCodec.unit(INSTANCE);

    private NearWaterOrePlacement() {
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int distance = ServerConfig.TOTONITE_WATER_DISTANCE.get();
        return IntStream.range(0, ServerConfig.TOTONITE_ATTEMPTS_PER_CHUNK.get())
                .mapToObj(i -> pickPosition(context, random, pos))
                .filter(candidate -> isNextToWater(context, candidate, distance));
    }

    private static BlockPos pickPosition(PlacementContext context, RandomSource random, BlockPos pos) {
        int x = pos.getX() + random.nextInt(16);
        int z = pos.getZ() + random.nextInt(16);
        int bottom = context.getMinBuildHeight();
        int height = context.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - bottom;
        return new BlockPos(x, bottom + random.nextInt(Math.max(height, 1)), z);
    }

    /** Looks for water straight in each of the six directions. A place inside the water does not count, there is no stone. */
    private static boolean isNextToWater(PlacementContext context, BlockPos pos, int distance) {
        if (isWater(context, pos)) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            for (int step = 1; step <= distance; step++) {
                if (isWater(context, cursor.setWithOffset(pos, direction.getStepX() * step, direction.getStepY() * step, direction.getStepZ() * step))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isWater(PlacementContext context, BlockPos pos) {
        return context.getBlockState(pos).getFluidState().is(FluidTags.WATER);
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.NEAR_WATER_ORE.get();
    }
}
