package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

/**
 * How far a settlement reaches and where its residents can sleep. Every bed under a roof belongs to it, no matter who built
 * the house, and moves the border outwards, so the next house can stand a little farther away.
 *
 * @param time the game time when it was measured
 */
public record SettlementSize(int radius, List<BlockPos> beds, long time) {
    static SettlementSize measure(ServerLevel level, BlockPos stand) {
        int radius = ServerConfig.SETTLEMENT_RADIUS.get();
        int maxRadius = Math.max(radius, ServerConfig.SETTLEMENT_MAX_RADIUS.get());
        PoiManager poiManager = level.getPoiManager();
        List<BlockPos> otherStands = poiManager.findAll(type -> type.is(ModPoiTypes.SETTLEMENT_STAND.getKey()), pos -> !pos.equals(stand),
                stand, 2 * maxRadius, PoiManager.Occupancy.ANY).toList();
        List<BlockPos> candidates = poiManager.findAll(type -> type.is(PoiTypes.HOME), pos -> isUnderRoof(level, pos), stand, maxRadius,
                        PoiManager.Occupancy.ANY)
                // Neighbors do not share houses.
                .filter(bed -> otherStands.stream().noneMatch(other -> other.distSqr(bed) < stand.distSqr(bed)))
                .sorted(Comparator.comparingDouble(stand::distSqr)).toList();
        int beds = 0;
        for (BlockPos bed : candidates) {
            double distance = Math.sqrt(stand.distSqr(bed));
            if (distance > radius) {
                break;
            }
            radius = Math.max(radius, Math.min(maxRadius, (int) distance + ServerConfig.SETTLEMENT_EXPANSION.get()));
            beds++;
        }
        return new SettlementSize(radius, candidates.subList(0, beds), level.getGameTime());
    }

    /** Nobody can tell about the roof of a house that is not loaded, so it counts. */
    static boolean isUnderRoof(ServerLevel level, BlockPos bed) {
        return !level.isLoaded(bed) || !level.canSeeSky(bed.above());
    }
}
