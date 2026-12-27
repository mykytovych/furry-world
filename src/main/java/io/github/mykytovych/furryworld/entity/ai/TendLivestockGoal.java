package io.github.mykytovych.furryworld.entity.ai;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.DogEntity;
import io.github.mykytovych.furryworld.registry.ModTags;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import org.jetbrains.annotations.Nullable;

/** Walks to a farm animal nearby and takes care of it: heals it, helps it grow up or feeds a pair so that they breed. */
public class TendLivestockGoal extends Goal {
    private static final int TICKS_PER_SECOND = 20;
    private static final int RETRY_TICKS = 3 * TICKS_PER_SECOND;
    private static final int GIVE_UP_TICKS = 10 * TICKS_PER_SECOND;
    private static final int REPATH_TICKS = 10;
    private static final double SEARCH_HEIGHT = 4.0;
    private static final double REACH = 2.0;
    /** Used when he cannot come closer, for example because of a fence. */
    private static final double MAX_REACH = 4.5;
    /** The distance at which vanilla animals look for a partner. */
    private static final double PARTNER_DISTANCE = 8.0;
    private static final float HEAL_AMOUNT = 4.0F;

    private final DogEntity herder;
    private final double speedModifier;
    @Nullable
    private Animal animal;
    private boolean started;
    private boolean finished;
    private int repathDelay;
    private long giveUpTime;
    private long nextStartTime;

    public TendLivestockGoal(DogEntity herder, double speedModifier) {
        this.herder = herder;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long time = herder.level().getGameTime();
        if (herder.isBaby() || time < nextStartTime) {
            return false;
        }
        nextStartTime = time + RETRY_TICKS;
        animal = chooseAnimal();
        return animal != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && animal != null && animal.isAlive() && herder.level().getGameTime() < giveUpTime;
    }

    @Override
    public void start() {
        started = false;
        finished = false;
        repathDelay = 0;
        giveUpTime = herder.level().getGameTime() + GIVE_UP_TICKS;
    }

    @Override
    public void stop() {
        int delay = finished ? ServerConfig.HERDER_TENDING_INTERVAL.get() * TICKS_PER_SECOND : RETRY_TICKS;
        nextStartTime = herder.level().getGameTime() + delay;
        animal = null;
        herder.getNavigation().stop();
    }

    @Override
    public void tick() {
        herder.getLookControl().setLookAt(animal);
        boolean cannotGetCloser = started && herder.getNavigation().isDone();
        if (herder.closerThan(animal, cannotGetCloser ? MAX_REACH : REACH)) {
            tend(animal);
            finished = true;
        } else if (--repathDelay <= 0) {
            repathDelay = adjustedTickDelay(REPATH_TICKS);
            herder.getNavigation().moveTo(animal, speedModifier);
            started = true;
        }
    }

    @Nullable
    private Animal chooseAnimal() {
        List<Animal> herd = findHerd();
        Optional<Animal> hurt = herd.stream().filter(TendLivestockGoal::isHurt)
                .min(Comparator.comparingDouble(herder::distanceToSqr));
        if (hurt.isPresent()) {
            return hurt.get();
        }
        List<Animal> needCare = herd.stream().filter(candidate -> candidate.isBaby() || findPartner(candidate, herd).isPresent()).toList();
        return Util.getRandomSafe(needCare.isEmpty() ? herd : needCare, herder.getRandom()).orElse(null);
    }

    private List<Animal> findHerd() {
        double radius = ServerConfig.HERDER_TENDING_RADIUS.get();
        return herder.level().getEntitiesOfClass(Animal.class, herder.getBoundingBox().inflate(radius, SEARCH_HEIGHT, radius),
                candidate -> candidate.isAlive() && candidate.getType().is(ModTags.LIVESTOCK));
    }

    private void tend(Animal target) {
        List<Animal> herd = findHerd();
        Optional<Animal> partner = findPartner(target, herd);
        if (isHurt(target)) {
            target.heal(HEAL_AMOUNT);
        } else if (target.isBaby()) {
            target.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-target.getAge()), true);
        } else if (partner.isPresent()) {
            target.setInLove(null);
            partner.get().setInLove(null);
        }
        ((ServerLevel) herder.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY(0.8), target.getZ(),
                5, 0.4, 0.3, 0.4, 0.0);
        target.playSound(SoundEvents.GENERIC_EAT, 0.5F, 1.0F);
        herder.playInteractAnimation();
    }

    private static boolean isHurt(Animal animal) {
        return animal.getHealth() < animal.getMaxHealth();
    }

    /** Finds a partner only while the herd of this kind of animal is small enough. */
    private static Optional<Animal> findPartner(Animal animal, List<Animal> herd) {
        long herdSize = herd.stream().filter(other -> other.getType() == animal.getType()).count();
        if (herdSize >= ServerConfig.HERDER_MAX_HERD_SIZE.get() || !canBreed(animal)) {
            return Optional.empty();
        }
        return herd.stream()
                .filter(other -> other != animal && other.getType() == animal.getType() && canBreed(other)
                        && other.closerThan(animal, PARTNER_DISTANCE))
                .min(Comparator.comparingDouble(animal::distanceToSqr));
    }

    private static boolean canBreed(Animal animal) {
        return animal.getAge() == 0 && animal.canFallInLove();
    }
}
