package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.entity.WolfEntity;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Leads a raider to the middle of the settlement and back there when he wanders off. */
public class RaidSettlementGoal extends Goal {
    private static final double ARRIVAL_DISTANCE = 12.0;
    private static final int PATH_ACCURACY = 3;
    /** He looks at more places than usual, so that he finds a way around houses and fences. */
    private static final float PATH_SEARCH_MULTIPLIER = 4.0F;
    /** If the best way brings him closer by less than this, he is in a dead end. */
    private static final double MIN_PROGRESS = 2.0;
    private static final int DETOUR_LENGTH = 12;
    private static final int DETOUR_HEIGHT = 4;
    private static final int PATH_INTERVAL = 20;

    private final WolfEntity wolf;
    private int nextPathTick;

    public RaidSettlementGoal(WolfEntity wolf) {
        this.wolf = wolf;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return wolf.getRaidTarget() != null && wolf.getTarget() == null
                && !wolf.getRaidTarget().closerToCenterThan(wolf.position(), ARRIVAL_DISTANCE);
    }

    @Override
    public void tick() {
        if (!wolf.getNavigation().isDone() || wolf.tickCount < nextPathTick) {
            return;
        }
        nextPathTick = wolf.tickCount + PATH_INTERVAL;
        BlockPos stand = wolf.getRaidTarget();
        wolf.getNavigation().setMaxVisitedNodesMultiplier(PATH_SEARCH_MULTIPLIER);
        Path path = wolf.getNavigation().createPath(stand, PATH_ACCURACY);
        wolf.getNavigation().resetMaxVisitedNodesMultiplier();
        // The game only plans paths for a short distance ahead, so the path often ends halfway.
        if (path != null && path.getEndNode() != null
                && Math.sqrt(path.getEndNode().asBlockPos().distSqr(stand)) + MIN_PROGRESS < Math.sqrt(wolf.blockPosition().distSqr(stand))) {
            wolf.getNavigation().moveTo(path, 1.0);
            return;
        }
        Vec3 detour = DefaultRandomPos.getPos(wolf, DETOUR_LENGTH, DETOUR_HEIGHT);
        if (detour != null) {
            wolf.getNavigation().moveTo(detour.x, detour.y, detour.z, 1.0);
        }
    }

    @Override
    public void stop() {
        wolf.getNavigation().stop();
    }
}
