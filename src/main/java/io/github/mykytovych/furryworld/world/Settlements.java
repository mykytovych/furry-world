package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

/** Finds settlements by their stands. The game indexes stands as points of interest, so the search is cheap. */
public final class Settlements {
    private Settlements() {
    }

    /** Returns the position of the closest settlement stand within the radius. */
    public static Optional<BlockPos> findNearest(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(type -> type.is(ModPoiTypes.SETTLEMENT_STAND.getKey()), pos, radius,
                PoiManager.Occupancy.ANY);
    }
}
