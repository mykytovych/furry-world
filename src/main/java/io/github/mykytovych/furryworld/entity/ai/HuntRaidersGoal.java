package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.entity.BearEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.world.SettlementRaids;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

/** When a raid drags on, a guardian looks for the barbarians that are left instead of waiting for them to come by. */
public class HuntRaidersGoal extends Goal {
    private static final int SEARCH_INTERVAL = 40;

    private final BearEntity guardian;
    private final double speed;
    @Nullable
    private WolfEntity raider;
    private int nextSearchTick;

    public HuntRaidersGoal(BearEntity guardian, double speed) {
        this.guardian = guardian;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (guardian.isBaby() || guardian.getHome() == null || guardian.getTarget() != null || guardian.tickCount < nextSearchTick) {
            return false;
        }
        nextSearchTick = guardian.tickCount + SEARCH_INTERVAL;
        raider = SettlementRaids.findRemainingRaider((ServerLevel) guardian.level(), guardian);
        return raider != null;
    }

    /** As soon as he sees the barbarian, he attacks, and that goal is more important. */
    @Override
    public boolean canContinueToUse() {
        return raider != null && raider.isAlive() && guardian.getTarget() == null && !guardian.getNavigation().isDone();
    }

    @Override
    public void start() {
        Path path = guardian.findLongPath(raider.blockPosition());
        if (path != null) {
            guardian.getNavigation().moveTo(path, speed);
        }
    }

    @Override
    public void stop() {
        raider = null;
        guardian.getNavigation().stop();
    }
}
