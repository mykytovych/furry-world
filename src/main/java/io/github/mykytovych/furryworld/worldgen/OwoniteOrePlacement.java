package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModPlacementModifiers;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Picks vein positions in a chunk using the count and heights from the config.
 * Vanilla modifiers read these numbers from data files, so players could not change them in the config.
 */
public final class OwoniteOrePlacement extends PlacementModifier {
    public static final OwoniteOrePlacement INSTANCE = new OwoniteOrePlacement();
    public static final MapCodec<OwoniteOrePlacement> CODEC = MapCodec.unit(INSTANCE);

    private OwoniteOrePlacement() {
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int first = ServerConfig.ORE_MIN_Y.get();
        int second = ServerConfig.ORE_MAX_Y.get();
        int minY = Math.min(first, second);
        int range = Math.max(first, second) - minY;
        int half = range / 2;

        return IntStream.range(0, ServerConfig.ORE_VEINS_PER_CHUNK.get()).mapToObj(i -> new BlockPos(
                pos.getX() + random.nextInt(16),
                // The sum of two rolls makes the middle of the range the most common height.
                minY + random.nextInt(half + 1) + random.nextInt(range - half + 1),
                pos.getZ() + random.nextInt(16)));
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.OWONITE_ORE.get();
    }
}
