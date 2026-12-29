package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.ServerConfig;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Picks vein positions in a chunk using the count and heights from the config.
 * Vanilla modifiers read these numbers from data files, so players could not change them in the config.
 */
public final class ConfiguredOrePlacement implements PlacementModifier {
    public static final MapCodec<ConfiguredOrePlacement> CODEC =
            StringRepresentable.fromEnum(Ore::values).fieldOf("ore").xmap(ConfiguredOrePlacement::new, placement -> placement.ore);

    private final Ore ore;

    private ConfiguredOrePlacement(Ore ore) {
        this.ore = ore;
    }

    @Override
    public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        int first = ore.minY.get();
        int second = ore.maxY.get();
        int minY = Math.min(first, second);
        int range = Math.max(first, second) - minY;
        int half = range / 2;

        for (int i = 0; i < ore.veinsPerChunk.get(); i++) {
            output.accept(new BlockPos(
                    pos.getX() + random.nextInt(16),
                    // The sum of two rolls makes the middle of the range the most common height.
                    minY + random.nextInt(half + 1) + random.nextInt(range - half + 1),
                    pos.getZ() + random.nextInt(16)));
        }
    }

    /** The veins of a chunk may start anywhere in it. */
    @Override
    public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 15);
    }

    @Override
    public MapCodec<ConfiguredOrePlacement> codec() {
        return CODEC;
    }

    private enum Ore implements StringRepresentable {
        OWONITE("owonite", ServerConfig.OWONITE_VEINS_PER_CHUNK, ServerConfig.OWONITE_MIN_Y, ServerConfig.OWONITE_MAX_Y),
        UWUNITE("uwunite", ServerConfig.UWUNITE_VEINS_PER_CHUNK, ServerConfig.UWUNITE_MIN_Y, ServerConfig.UWUNITE_MAX_Y);

        private final String name;
        private final ModConfigSpec.IntValue veinsPerChunk;
        private final ModConfigSpec.IntValue minY;
        private final ModConfigSpec.IntValue maxY;

        Ore(String name, ModConfigSpec.IntValue veinsPerChunk, ModConfigSpec.IntValue minY, ModConfigSpec.IntValue maxY) {
            this.name = name;
            this.veinsPerChunk = veinsPerChunk;
            this.minY = minY;
            this.maxY = maxY;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
