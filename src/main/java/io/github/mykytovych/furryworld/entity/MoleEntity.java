package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.world.SettlementGift;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/** A miner. He carries a pickaxe and shares ore and stones with players his settlement knows. */
public class MoleEntity extends SharingResidentEntity<MoleVariant> {
    private static final ResourceKey<LootTable> GIFT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "gameplay/miner_gift"));

    public MoleEntity(EntityType<? extends MoleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected MoleVariant[] variants() {
        return MoleVariant.values();
    }

    @Override
    protected SettlementGift gift() {
        return SettlementGift.ORE;
    }

    @Override
    protected List<ItemStack> createGift(ServerLevel level) {
        return rollGift(level, GIFT);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ARMADILLO_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ARMADILLO_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ARMADILLO_DEATH;
    }
}
