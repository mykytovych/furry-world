package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.entity.FoxEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<FoxEntity>> FOX = ENTITY_TYPES.register("fox",
            id -> EntityType.Builder.of(FoxEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(10)
                    .build(id.toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<WolfEntity>> WOLF = ENTITY_TYPES.register("wolf",
            id -> EntityType.Builder.of(WolfEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(8)
                    .build(id.toString()));

    private ModEntities() {
    }

    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(FOX.get(), FoxEntity.createAttributes().build());
        event.put(WOLF.get(), WolfEntity.createAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(WOLF.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WolfEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
