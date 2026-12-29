package io.github.mykytovych.furryworld.entity;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import org.jspecify.annotations.Nullable;

/** The classic voice of a vanilla wolf. Barbarian wolves and herder dogs borrow it. */
final class CanineSounds {
    private CanineSounds() {
    }

    @Nullable
    static SoundEvent get(Function<WolfSoundVariant.WolfSoundSet, Optional<Holder<SoundEvent>>> sound) {
        return sound.apply(SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds()).map(Holder::value).orElse(null);
    }
}
