package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.entity.FoxEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** Keeps a companion close to his player. He comes closer when he has something to hand over. */
public class FollowOwnerGoal extends Goal {
    private static final double START_DISTANCE = 6.0;
    private static final double STOP_DISTANCE = 2.5;
    private static final double TELEPORT_DISTANCE = 14.0;
    private static final int PATH_INTERVAL = 10;

    private final FoxEntity fox;
    private final double speed;
    @Nullable
    private Player owner;
    private int nextPathTick;

    public FollowOwnerGoal(FoxEntity fox, double speed) {
        this.fox = fox;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        owner = fox.getActiveOwner();
        return owner != null && fox.distanceTo(owner) > (fox.hasItemsFor(owner) ? STOP_DISTANCE : START_DISTANCE);
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner == fox.getActiveOwner() && fox.distanceTo(owner) > STOP_DISTANCE;
    }

    @Override
    public void start() {
        nextPathTick = 0;
    }

    @Override
    public void tick() {
        fox.getLookControl().setLookAt(owner);
        if (fox.tickCount < nextPathTick) {
            return;
        }
        nextPathTick = fox.tickCount + PATH_INTERVAL;
        if (fox.distanceTo(owner) > TELEPORT_DISTANCE) {
            // While the player is in the air there may be no place, then he tries again a moment later.
            fox.teleportNear(owner.blockPosition());
        } else {
            fox.getNavigation().moveTo(owner, speed);
        }
    }

    @Override
    public void stop() {
        owner = null;
        fox.getNavigation().stop();
    }
}
