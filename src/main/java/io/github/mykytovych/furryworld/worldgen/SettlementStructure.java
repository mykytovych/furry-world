package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import org.jspecify.annotations.Nullable;

/** A settlement built from jigsaw pieces like a vanilla village, but only on dry and fairly flat ground. The bigger it is, the more it needs. */
public class SettlementStructure extends Structure {
    public static final MapCodec<SettlementStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.simpleMap(Size.CODEC, StructureTemplatePool.CODEC, StringRepresentable.keys(Size.values())).fieldOf("start_pools")
                    .forGetter(structure -> structure.startPools)
    ).apply(instance, SettlementStructure::new));

    /** The square, then the streets, then the buildings. */
    private static final int MAX_DEPTH = 2;
    private static final int MAX_DISTANCE_FROM_CENTER = 80;
    private static final int GROUND_CHECK_STEP = 16;
    private static final ResourceKey<StructureTemplatePool> FORGE_POOL = plotPool("forge");
    private static final ResourceKey<StructureTemplatePool> HOME_POOL = plotPool("home");

    private final Map<Size, Holder<StructureTemplatePool>> startPools;

    public SettlementStructure(StructureSettings settings, Map<Size, Holder<StructureTemplatePool>> startPools) {
        super(settings);
        this.startPools = startPools;
    }

    private static ResourceKey<StructureTemplatePool> plotPool(String name) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "settlement/plots/" + name));
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos start = context.chunkPos().getWorldPosition();
        Size size = isBiomeSuitable(context, start) ? chooseSize(context, start) : null;
        if (size == null || !startPools.containsKey(size)) {
            return Optional.empty();
        }
        return JigsawPlacement.addPieces(context, startPools.get(size), Optional.empty(), MAX_DEPTH, start, false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG), new JigsawStructure.MaxDistance(MAX_DISTANCE_FROM_CENTER), choosePools(context, size),
                DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    /** A forge stands in every large settlement and in some of the medium ones. In the others its place goes to one more home. */
    private static PoolAliasLookup choosePools(GenerationContext context, Size size) {
        boolean hasForge = size == Size.LARGE || context.random().nextDouble() < ServerConfig.SETTLEMENT_FORGE_CHANCE.get();
        return hasForge ? PoolAliasLookup.EMPTY : pool -> pool.equals(FORGE_POOL) ? HOME_POOL : pool;
    }

    /** Where there is no room for the chosen size, a smaller settlement may still fit. */
    @Nullable
    private static Size chooseSize(GenerationContext context, BlockPos center) {
        double roll = context.random().nextDouble();
        double small = ServerConfig.SETTLEMENT_SMALL_CHANCE.get();
        int size = (roll < small ? Size.SMALL : roll < small + ServerConfig.SETTLEMENT_LARGE_CHANCE.get() ? Size.LARGE : Size.MEDIUM).ordinal();
        while (size >= 0 && !isGroundSuitable(context, center, Size.values()[size].radius)) {
            size--;
        }
        return size < 0 ? null : Size.values()[size];
    }

    /** The game checks the biome later anyway. Doing it first skips the slow ground check in most of the wrong places. */
    private static boolean isBiomeSuitable(GenerationContext context, BlockPos pos) {
        int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
        return context.validBiome().test(context.noiseBiomeResolver().getNoiseBiome(QuartPos.fromBlock(pos.getX()),
                QuartPos.fromBlock(surface), QuartPos.fromBlock(pos.getZ())));
    }

    private static boolean isGroundSuitable(GenerationContext context, BlockPos center, int radius) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        // The slope may be the same for all sizes, so a big settlement stretches over more height.
        int maxDifference = ServerConfig.SETTLEMENT_MAX_HEIGHT_DIFFERENCE.get() * radius / Size.SMALL.radius;
        for (int x = -radius; x <= radius; x += GROUND_CHECK_STEP) {
            for (int z = -radius; z <= radius; z += GROUND_CHECK_STEP) {
                BlockPos pos = center.offset(x, 0, z);
                int surface = getHeight(context, pos, Heightmap.Types.WORLD_SURFACE_WG);
                lowest = Math.min(lowest, surface);
                highest = Math.max(highest, surface);
                if (highest - lowest > maxDifference || isWater(context, pos, surface)) {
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
        return context.chunkGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(), type, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SETTLEMENT.get();
    }

    /** From the smallest to the biggest. */
    public enum Size implements StringRepresentable {
        SMALL(24),
        MEDIUM(32),
        LARGE(40);

        private static final Codec<Size> CODEC = StringRepresentable.fromEnum(Size::values);

        /** How far around the middle the ground has to be good. */
        private final int radius;

        Size(int radius) {
            this.radius = radius;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
