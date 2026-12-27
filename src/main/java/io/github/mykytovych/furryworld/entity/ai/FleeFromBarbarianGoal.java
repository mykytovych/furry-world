package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Makes a resident run from a barbarian he can see, no matter whether he is outside or in a house.
 * It is more important than hiding: once he got away, {@link HideInBuildingGoal} takes over.
 */
public class FleeFromBarbarianGoal extends Goal {
    private static final double SPEED = 1.5;
    private static final int RETRY_TICKS = 10;
    private static final int RUN_DISTANCE = 16;
    private static final int RUN_HEIGHT = 7;
    private static final int RUN_ATTEMPTS = 8;
    /** A way that comes closer to the barbarian than this is only for those who have no other one. */
    private static final double SAFE_DISTANCE = 2.5;
    /** How many blocks ahead of the barbarian he has to reach a house, so that the door closes in time. */
    private static final double SHELTER_LEAD = 8.0;
    private static final int MAX_SHELTERS = 3;

    private final ResidentEntity<?> resident;
    @Nullable
    private WolfEntity barbarian;
    @Nullable
    private Path escape;
    private int nextTryTick;

    public FleeFromBarbarianGoal(ResidentEntity<?> resident) {
        this.resident = resident;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!resident.isTimid() || resident.isAwayFromHome() || resident.tickCount < nextTryTick) {
            return false;
        }
        barbarian = findBarbarian();
        if (barbarian == null) {
            return false;
        }
        nextTryTick = resident.tickCount + RETRY_TICKS;
        escape = findEscape();
        return escape != null;
    }

    @Override
    public void start() {
        resident.getNavigation().moveTo(escape, SPEED);
        nextTryTick = 0;
    }

    /** Stops when he arrived, got away or when the barbarian is about to get there first. Then he thinks again. */
    @Override
    public boolean canContinueToUse() {
        if (resident.getNavigation().isDone() || !barbarian.isAlive()) {
            return false;
        }
        double distance = resident.distanceTo(barbarian);
        BlockPos end = escape.getEndNode().asBlockPos();
        return distance < 2.0 * ServerConfig.RESIDENT_FLEE_RADIUS.get()
                && (distance < SAFE_DISTANCE || distanceTo(end, resident.position()) < distanceTo(end, barbarian.position()));
    }

    @Override
    public void stop() {
        resident.getNavigation().stop();
        barbarian = null;
        escape = null;
    }

    /** Walls protect him, so he only cares about a barbarian he sees or was just hit by. */
    @Nullable
    private WolfEntity findBarbarian() {
        return resident.level().getEntitiesOfClass(WolfEntity.class, resident.getBoundingBox().inflate(ServerConfig.RESIDENT_FLEE_RADIUS.get()),
                        wolf -> wolf.isAlive() && (wolf == resident.getLastHurtByMob() || resident.getSensing().hasLineOfSight(wolf))).stream()
                .min(Comparator.comparingDouble(resident::distanceToSqr)).orElse(null);
    }

    @Nullable
    private Path findEscape() {
        Vec3 danger = barbarian.position();
        List<BlockPos> beds = resident.findShelters();
        List<BlockPos> shelters = beds.stream()
                .filter(bed -> distanceTo(bed, danger) > distanceTo(bed, resident.position()) + SHELTER_LEAD)
                .sorted(Comparator.comparingDouble(bed -> distanceTo(bed, resident.position()))).limit(MAX_SHELTERS).toList();
        for (BlockPos shelter : shelters) {
            Path path = resident.findLongPath(shelter);
            if (isUsable(path) && isSafe(path, danger)) {
                return path;
            }
        }

        Path best = null;
        double bestDistance = resident.distanceTo(barbarian);
        for (int attempt = 0; attempt < RUN_ATTEMPTS; attempt++) {
            Vec3 pos = DefaultRandomPos.getPosAway(resident, RUN_DISTANCE, RUN_HEIGHT, danger);
            if (pos == null || pos.distanceTo(danger) <= bestDistance) {
                continue;
            }
            Path path = resident.getNavigation().createPath(pos.x, pos.y, pos.z, 0);
            if (isUsable(path) && isSafe(path, danger)) {
                best = path;
                bestDistance = pos.distanceTo(danger);
            }
        }
        return best != null ? best : findWayPastBarbarian(beds, danger);
    }

    /** He is cornered, for example in a room with one door. It is still better to slip past than to stand there. */
    @Nullable
    private Path findWayPastBarbarian(List<BlockPos> beds, Vec3 danger) {
        double fleeRadius = ServerConfig.RESIDENT_FLEE_RADIUS.get();
        // The square with the stand is always there, even if the other houses are too far away.
        Stream<BlockPos> places = Stream.concat(
                beds.stream().sorted(Comparator.comparingDouble(bed -> -distanceTo(bed, danger))).limit(MAX_SHELTERS),
                Stream.ofNullable(resident.getHome()));
        for (BlockPos place : places.filter(place -> distanceTo(place, danger) > fleeRadius).toList()) {
            Path path = resident.findLongPath(place);
            if (isUsable(path)) {
                return path;
            }
        }
        for (int attempt = 0; attempt < RUN_ATTEMPTS; attempt++) {
            Vec3 pos = DefaultRandomPos.getPos(resident, RUN_DISTANCE, RUN_HEIGHT);
            if (pos != null && pos.distanceTo(danger) > fleeRadius) {
                Path path = resident.getNavigation().createPath(pos.x, pos.y, pos.z, 0);
                if (isUsable(path)) {
                    return path;
                }
            }
        }
        return null;
    }

    private static boolean isUsable(@Nullable Path path) {
        return path != null && path.canReach() && path.getNodeCount() > 1;
    }

    private static boolean isSafe(Path path, Vec3 danger) {
        // The first node is where he stands now.
        for (int i = 1; i < path.getNodeCount(); i++) {
            if (distanceTo(path.getNodePos(i), danger) < SAFE_DISTANCE) {
                return false;
            }
        }
        return true;
    }

    private static double distanceTo(BlockPos pos, Vec3 target) {
        return Math.sqrt(pos.distToCenterSqr(target));
    }
}
