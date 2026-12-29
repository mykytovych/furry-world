package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.ServerConfig;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

/** Picks vein positions next to any water, at any height from the bottom of the world to the surface. */
public final class NearWaterOrePlacement implements PlacementModifier {
    public static final NearWaterOrePlacement INSTANCE = new NearWaterOrePlacement();
    public static final MapCodec<NearWaterOrePlacement> CODEC = MapCodec.unit(INSTANCE);

    private NearWaterOrePlacement() {
    }

    @Override
    public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        int distance = ServerConfig.TOTONITE_WATER_DISTANCE.get();
        for (int i = 0; i < ServerConfig.TOTONITE_ATTEMPTS_PER_CHUNK.get(); i++) {
            BlockPos candidate = pickPosition(context, random, pos);
            if (isNextToWater(context, candidate, distance)) {
                output.accept(candidate);
            }
        }
    }

    private static BlockPos pickPosition(PlacementContext context, RandomSource random, BlockPos pos) {
        int x = pos.getX() + random.nextInt(16);
        int z = pos.getZ() + random.nextInt(16);
        int bottom = context.getMinY();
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

    /** The veins of a chunk may start anywhere in it. */
    @Override
    public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 15);
    }

    @Override
    public MapCodec<NearWaterOrePlacement> codec() {
        return CODEC;
    }
}
