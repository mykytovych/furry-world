package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.entity.ResidentEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A cub chases somebody, preferably another cub, and runs away as soon as he has caught him. */
public class PlayTagGoal extends Goal {
    private static final int AVERAGE_PAUSE = 100;
    private static final int MAX_CHASE_TICKS = 160;
    private static final double SEARCH_RADIUS = 12.0;
    private static final double CATCH_DISTANCE = 1.5;
    private static final int RUN_DISTANCE = 10;
    private static final int RUN_HEIGHT = 4;
    private static final int PATH_INTERVAL = 10;

    private final ResidentEntity<?> cub;
    private final double speed;
    @Nullable
    private ResidentEntity<?> friend;
    private boolean caught;
    private int chaseEndTick;

    public PlayTagGoal(ResidentEntity<?> cub, double speed) {
        this.cub = cub;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!cub.isBaby() || !cub.level().isBrightOutside() || cub.getRandom().nextInt(reducedTickDelay(AVERAGE_PAUSE)) != 0) {
            return false;
        }
        List<ResidentEntity<?>> others = cub.level().getEntitiesOfClass(ResidentEntity.class, cub.getBoundingBox().inflate(SEARCH_RADIUS),
                        other -> other != cub && other.isAlive()).stream().<ResidentEntity<?>>map(other -> other).toList();
        List<ResidentEntity<?>> cubs = others.stream().filter(ResidentEntity::isBaby).toList();
        friend = Util.getRandomSafe(cubs.isEmpty() ? others : cubs, cub.getRandom()).orElse(null);
        return friend != null;
    }

    @Override
    public void start() {
        caught = false;
        chaseEndTick = cub.tickCount + MAX_CHASE_TICKS;
    }

    @Override
    public boolean canContinueToUse() {
        return caught ? !cub.getNavigation().isDone() : friend.isAlive() && cub.tickCount < chaseEndTick;
    }

    @Override
    public void stop() {
        friend = null;
        cub.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (caught) {
            return;
        }
        if (cub.closerThan(friend, CATCH_DISTANCE)) {
            caught = true;
            cub.getJumpControl().jump();
            Vec3 away = DefaultRandomPos.getPosAway(cub, RUN_DISTANCE, RUN_HEIGHT, friend.position());
            if (away != null) {
                cub.getNavigation().moveTo(away.x, away.y, away.z, speed);
            }
        } else if (cub.tickCount % PATH_INTERVAL == 0) {
            cub.getNavigation().moveTo(friend, speed);
        }
    }
}
