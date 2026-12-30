package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.registry.ModEntities;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jspecify.annotations.Nullable;

/** When his settlement has a free bed, he meets another adult by day, and a cub appears. */
public class RaiseCubGoal extends Goal {
    private static final int CHECK_INTERVAL = 100;
    private static final double SEARCH_RADIUS = 24.0;
    private static final double MEETING_DISTANCE = 2.5;
    private static final int MEETING_TICKS = 60;
    private static final int GIVE_UP_TICKS = 400;
    private static final int HEART_INTERVAL = 10;
    private static final int PATH_INTERVAL = 10;

    private final ResidentEntity<?> resident;
    private final double speed;
    @Nullable
    private ResidentEntity<?> partner;
    private int nextCheckTick;
    private int giveUpTick;
    private int meetingTicks;

    public RaiseCubGoal(ResidentEntity<?> resident, double speed) {
        this.resident = resident;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (resident.tickCount < nextCheckTick) {
            return false;
        }
        nextCheckTick = resident.tickCount + CHECK_INTERVAL + resident.getRandom().nextInt(CHECK_INTERVAL);
        ServerLevel level = (ServerLevel) resident.level();
        if (!isFree(resident) || !level.isBrightOutside() || !Settlements.isReadyForCub(level, resident.getHome())) {
            return false;
        }
        partner = level.getEntitiesOfClass(ResidentEntity.class, resident.getBoundingBox().inflate(SEARCH_RADIUS), this::isPartner).stream()
                .min(Comparator.comparingDouble(resident::distanceToSqr)).orElse(null);
        return partner != null;
    }

    private boolean isPartner(ResidentEntity<?> other) {
        return other != resident && isFree(other) && resident.getHome().equals(other.getHome());
    }

    private static boolean isFree(ResidentEntity<?> resident) {
        return resident.isAlive() && !resident.isBaby() && resident.getHome() != null && !resident.isAwayFromHome()
                && resident.getTarget() == null && resident.getLastHurtByMob() == null;
    }

    @Override
    public boolean canContinueToUse() {
        return partner != null && isFree(resident) && isPartner(partner) && resident.tickCount < giveUpTick;
    }

    @Override
    public void start() {
        meetingTicks = 0;
        giveUpTick = resident.tickCount + GIVE_UP_TICKS;
    }

    @Override
    public void stop() {
        partner = null;
        resident.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        // The game may call this once more after the cub is born.
        if (partner == null) {
            return;
        }
        resident.getLookControl().setLookAt(partner);
        if (!resident.closerThan(partner, MEETING_DISTANCE) || !resident.hasLineOfSight(partner)) {
            meetingTicks = 0;
            if (resident.tickCount % PATH_INTERVAL == 0) {
                resident.getNavigation().moveTo(partner, speed);
            }
            return;
        }
        resident.getNavigation().stop();
        partner.getNavigation().stop();
        partner.getLookControl().setLookAt(resident);
        if (meetingTicks++ % HEART_INTERVAL == 0) {
            showHearts(resident);
            showHearts(partner);
        }
        if (meetingTicks >= MEETING_TICKS) {
            ServerLevel level = (ServerLevel) resident.level();
            // Another pair may have been faster.
            if (Settlements.isReadyForCub(level, resident.getHome())) {
                bearCub(level, resident.blockPosition(), resident.getHome());
            }
            partner = null;
        }
    }

    private static void showHearts(ResidentEntity<?> resident) {
        ((ServerLevel) resident.level()).sendParticles(ParticleTypes.HEART, resident.getX(), resident.getY(1.1), resident.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
    }

    /** Who the cub will be does not depend on his parents. Returns false if the config allows nobody. */
    public static boolean bearCub(ServerLevel level, BlockPos pos, BlockPos stand) {
        EntityType<? extends ResidentEntity<?>> type = WeightedList.<EntityType<? extends ResidentEntity<?>>>builder()
                .add(ModEntities.FOX.get(), ServerConfig.CUB_FOX_WEIGHT.get())
                .add(ModEntities.DOG.get(), ServerConfig.CUB_DOG_WEIGHT.get())
                .add(ModEntities.BEAR.get(), ServerConfig.CUB_BEAR_WEIGHT.get())
                .add(ModEntities.MOLE.get(), ServerConfig.CUB_MOLE_WEIGHT.get())
                .add(ModEntities.BEAVER.get(), ServerConfig.CUB_BEAVER_WEIGHT.get())
                .build().getRandom(level.getRandom()).orElse(null);
        ResidentEntity<?> cub = type == null ? null : type.create(level, EntitySpawnReason.BREEDING);
        if (cub == null) {
            return false;
        }
        cub.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
        cub.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.BREEDING, null);
        cub.setBaby(true);
        cub.settleAt(stand);
        level.addFreshEntityWithPassengers(cub);
        showHearts(cub);
        Settlements.postponeBirths(level, stand);
        Settlements.getPlayersInside(level, stand).forEach(player -> ModTriggers.DEED.get().trigger(player, Deed.WELCOME_CUB));
        Settlements.announce(level, stand, Component.translatable("message.furry_world.cub.born", type.getDescription()));
        return true;
    }
}
