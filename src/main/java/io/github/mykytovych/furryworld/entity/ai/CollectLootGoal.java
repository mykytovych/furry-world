package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.FoxEntity;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** A companion picks up items that lie around his player. He does not touch things that players threw away. */
public class CollectLootGoal extends Goal {
    private static final int SEARCH_INTERVAL = 10;
    private static final int PATH_INTERVAL = 10;
    private static final int GIVE_UP_TICKS = 100;
    /** After this time he tries again to reach the items he gave up on. */
    private static final int FORGET_TICKS = 600;

    private final FoxEntity fox;
    private final double speed;
    private final Set<UUID> unreachable = new HashSet<>();
    @Nullable
    private ItemEntity item;
    private int nextSearchTick;
    private int nextPathTick;
    private int giveUpTick;
    private int forgetTick;

    public CollectLootGoal(FoxEntity fox, double speed) {
        this.fox = fox;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Player owner = fox.getActiveOwner();
        if (owner == null || fox.tickCount < nextSearchTick) {
            return false;
        }
        nextSearchTick = fox.tickCount + SEARCH_INTERVAL;
        if (fox.tickCount >= forgetTick) {
            forgetTick = fox.tickCount + FORGET_TICKS;
            unreachable.clear();
        }
        item = fox.level().getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(ServerConfig.COMPANION_LOOT_RADIUS.get()),
                        candidate -> isWanted(candidate, owner) && !unreachable.contains(candidate.getUUID()))
                .stream().min(Comparator.comparingDouble(fox::distanceToSqr)).orElse(null);
        return item != null;
    }

    @Override
    public boolean canContinueToUse() {
        Player owner = fox.getActiveOwner();
        return item != null && owner != null && isWanted(item, owner);
    }

    private boolean isWanted(ItemEntity candidate, Player owner) {
        return candidate.isAlive() && !candidate.hasPickUpDelay() && candidate.getTarget() == null && !(candidate.getOwner() instanceof Player)
                && candidate.closerThan(owner, ServerConfig.COMPANION_LOOT_RADIUS.get()) && fox.getInventory().canAddItem(candidate.getItem());
    }

    @Override
    public void start() {
        giveUpTick = fox.tickCount + GIVE_UP_TICKS;
        nextPathTick = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        // The game checks canContinueToUse only every second tick, so the item may be gone already.
        if (item == null) {
            return;
        }
        fox.getLookControl().setLookAt(item);
        if (fox.getBoundingBox().inflate(1.0, 0.5, 1.0).intersects(item.getBoundingBox())) {
            fox.collect(item);
            item = null;
        } else if (fox.tickCount >= giveUpTick) {
            unreachable.add(item.getUUID());
            item = null;
        } else if (fox.tickCount >= nextPathTick) {
            nextPathTick = fox.tickCount + PATH_INTERVAL;
            fox.getNavigation().moveTo(item, speed);
        }
    }

    @Override
    public void stop() {
        item = null;
        fox.getNavigation().stop();
    }
}
