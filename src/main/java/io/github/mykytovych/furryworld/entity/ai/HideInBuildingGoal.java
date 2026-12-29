package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.world.SettlementRaids;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.pathfinder.Path;
import org.jspecify.annotations.Nullable;

/** Takes a resident to a bed under a roof in his settlement and keeps him there at night, during a raid or while a barbarian is near. */
public class HideInBuildingGoal extends Goal {
    private static final double WALK_SPEED = 0.9;
    private static final double RUN_SPEED = 1.4;
    /** How many steps from the bed he may stop. The room may be crowded, so this is more than one. */
    private static final int MAX_STEPS_TO_BED = 5;
    private static final int DANGER_CHECK_INTERVAL = 10;
    private static final int CALM_DOWN_TICKS = 200;
    private static final int RETRY_TICKS = 60;
    private static final int MAX_ATTEMPTS = 4;

    private final ResidentEntity<?> resident;
    @Nullable
    private BlockPos bed;
    private int attempts;
    private long nextDangerCheck;
    private long dangerEndTime;
    private long nextTryTime;

    public HideInBuildingGoal(ResidentEntity<?> resident) {
        this.resident = resident;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!needsShelter() || time() < nextTryTime) {
            return false;
        }
        nextTryTime = time() + RETRY_TICKS;
        bed = chooseBed(isInDanger());
        return bed != null;
    }

    @Override
    public boolean canContinueToUse() {
        return bed != null && needsShelter();
    }

    @Override
    public void stop() {
        bed = null;
        resident.getNavigation().stop();
    }

    @Override
    public void tick() {
        resident.getNavigation().setSpeedModifier(isInDanger() ? RUN_SPEED : WALK_SPEED);
        if (!resident.getNavigation().isDone() || time() < nextTryTime) {
            return;
        }
        nextTryTime = time() + RETRY_TICKS;
        Path path = resident.findLongPath(bed);
        if (isHidden(path)) {
            attempts = 0;
            return;
        }
        if (attempts++ >= MAX_ATTEMPTS) {
            attempts = 0;
            bed = chooseBed(false);
            path = bed == null ? null : resident.findLongPath(bed);
        }
        if (path != null) {
            resident.getNavigation().moveTo(path, isInDanger() ? RUN_SPEED : WALK_SPEED);
        }
    }

    @Override
    public void start() {
        attempts = 0;
        nextTryTime = 0;
    }

    /** The bed may be close, but behind a wall. He is in the room only if the way to it is short and has no door. */
    private boolean isHidden(@Nullable Path path) {
        if (path == null || !path.canReach() || path.getNodeCount() > MAX_STEPS_TO_BED + 1
                || resident.level().canSeeSky(resident.blockPosition())) {
            return false;
        }
        for (int i = 0; i < path.getNodeCount(); i++) {
            if (resident.level().getBlockState(path.getNodePos(i)).getBlock() instanceof DoorBlock) {
                return false;
            }
        }
        return true;
    }

    private boolean needsShelter() {
        return resident.isTimid() && !resident.isAwayFromHome() && (resident.level().isDarkOutside() || isInDanger());
    }

    /** He stays careful for a while after the barbarian is gone. */
    private boolean isInDanger() {
        if (time() >= nextDangerCheck) {
            nextDangerCheck = time() + DANGER_CHECK_INTERVAL;
            double radius = ServerConfig.RESIDENT_DANGER_RADIUS.get();
            boolean raid = resident.getHome() != null && SettlementRaids.isActive((ServerLevel) resident.level(), resident.getHome());
            if (raid || !findBarbarians(radius).isEmpty()) {
                dangerEndTime = time() + CALM_DOWN_TICKS;
            }
        }
        return time() < dangerEndTime;
    }

    private List<WolfEntity> findBarbarians(double radius) {
        return resident.level().getEntitiesOfClass(WolfEntity.class, resident.getBoundingBox().inflate(radius), WolfEntity::isAlive);
    }

    /**
     * In danger he runs to the closest bed, but not to one a barbarian would reach first. Otherwise he takes
     * a random one, so that not everybody ends up in the same house.
     */
    @Nullable
    private BlockPos chooseBed(boolean closest) {
        List<BlockPos> beds = resident.findShelters();
        if (closest) {
            List<WolfEntity> barbarians = findBarbarians(ServerConfig.RESIDENT_DANGER_RADIUS.get());
            Comparator<BlockPos> byDistance = Comparator.comparingDouble(pos -> pos.distToCenterSqr(resident.position()));
            return beds.stream()
                    .filter(pos -> barbarians.stream().noneMatch(wolf -> pos.distToCenterSqr(wolf.position()) < pos.distToCenterSqr(resident.position())))
                    .min(byDistance).or(() -> beds.stream().min(byDistance)).orElse(null);
        }
        return Util.getRandomSafe(beds, resident.getRandom()).orElse(null);
    }

    private long time() {
        return resident.level().getGameTime();
    }
}
