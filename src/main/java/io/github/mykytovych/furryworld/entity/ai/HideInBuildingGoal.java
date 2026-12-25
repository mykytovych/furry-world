package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import org.jetbrains.annotations.Nullable;

/** Takes a resident to a bed under a roof in his settlement and keeps him there at night or while a barbarian is near. */
public class HideInBuildingGoal extends Goal {
    private static final double WALK_SPEED = 0.9;
    private static final double RUN_SPEED = 1.4;
    /** How close to the bed he has to stop. The room may be crowded, so this is more than one block. */
    private static final double ARRIVAL_DISTANCE = 3.0;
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
        if (!resident.getNavigation().isDone() || isHidden() || time() < nextTryTime) {
            return;
        }
        nextTryTime = time() + RETRY_TICKS;
        // A long way takes a few attempts, because the game only plans paths for a short distance ahead.
        if (attempts++ >= MAX_ATTEMPTS) {
            attempts = 0;
            bed = chooseBed(false);
        }
        if (bed != null) {
            resident.getNavigation().moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, WALK_SPEED);
        }
    }

    @Override
    public void start() {
        attempts = 0;
        nextTryTime = 0;
    }

    private boolean isHidden() {
        return bed.closerToCenterThan(resident.position(), ARRIVAL_DISTANCE)
                && !resident.level().canSeeSky(resident.blockPosition());
    }

    private boolean needsShelter() {
        return resident.level().isNight() || isInDanger();
    }

    /** He stays careful for a while after the barbarian is gone. */
    private boolean isInDanger() {
        if (time() >= nextDangerCheck) {
            nextDangerCheck = time() + DANGER_CHECK_INTERVAL;
            double radius = ServerConfig.RESIDENT_DANGER_RADIUS.get();
            if (!resident.level().getEntitiesOfClass(WolfEntity.class, resident.getBoundingBox().inflate(radius), WolfEntity::isAlive).isEmpty()) {
                dangerEndTime = time() + CALM_DOWN_TICKS;
            }
        }
        return time() < dangerEndTime;
    }

    /** In danger he runs to the closest bed. Otherwise he takes a random one, so that not everybody ends up in the same house. */
    @Nullable
    private BlockPos chooseBed(boolean closest) {
        BlockPos home = resident.getHome();
        if (home == null) {
            return null;
        }
        ServerLevel level = (ServerLevel) resident.level();
        List<BlockPos> beds = level.getPoiManager().findAll(type -> type.is(PoiTypes.HOME), pos -> !level.canSeeSky(pos.above()), home,
                ServerConfig.SETTLEMENT_RADIUS.get(), PoiManager.Occupancy.ANY).toList();
        if (closest) {
            return beds.stream().min(Comparator.comparingDouble(pos -> pos.distToCenterSqr(resident.position()))).orElse(null);
        }
        return Util.getRandomSafe(beds, resident.getRandom()).orElse(null);
    }

    private long time() {
        return resident.level().getGameTime();
    }
}
