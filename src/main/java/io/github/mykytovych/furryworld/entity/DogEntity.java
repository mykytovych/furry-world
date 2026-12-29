package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.TendLivestockGoal;
import io.github.mykytovych.furryworld.registry.ModTags;
import io.github.mykytovych.furryworld.world.SettlementGift;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A herder. He looks after farm animals and shares food once per game day with players his settlement knows. */
public class DogEntity extends SharingResidentEntity<DogVariant> {
    public DogEntity(EntityType<? extends DogEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(4, new TendLivestockGoal(this, 0.9));
    }

    @Override
    protected DogVariant[] variants() {
        return DogVariant.values();
    }

    @Override
    protected SettlementGift gift() {
        return SettlementGift.FOOD;
    }

    @Override
    protected List<ItemStack> createGift(ServerLevel level) {
        return BuiltInRegistries.ITEM.getRandomElementOf(ModTags.HERDER_FOOD, getRandom())
                .map(food -> new ItemStack(food, ServerConfig.HERDER_FOOD_COUNT.get())).stream().toList();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return CanineSounds.get(WolfSoundVariant.WolfSoundSet::ambientSound);
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return CanineSounds.get(WolfSoundVariant.WolfSoundSet::hurtSound);
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return CanineSounds.get(WolfSoundVariant.WolfSoundSet::deathSound);
    }
}
