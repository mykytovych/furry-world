package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.SettlementPlacement;
import io.github.mykytovych.furryworld.worldgen.SettlementPoolElement;
import io.github.mykytovych.furryworld.worldgen.SettlementStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {
    private static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, FurryWorld.MOD_ID);
    private static final DeferredRegister<StructurePlacementType<?>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, FurryWorld.MOD_ID);
    private static final DeferredRegister<StructurePoolElementType<?>> POOL_ELEMENT_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_POOL_ELEMENT, FurryWorld.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<SettlementStructure>> SETTLEMENT =
            TYPES.register("settlement", () -> () -> SettlementStructure.CODEC);

    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<SettlementPlacement>> SETTLEMENT_PLACEMENT =
            PLACEMENT_TYPES.register("settlement", () -> () -> SettlementPlacement.CODEC);

    public static final DeferredHolder<StructurePoolElementType<?>, StructurePoolElementType<SettlementPoolElement>> SETTLEMENT_POOL_ELEMENT =
            POOL_ELEMENT_TYPES.register("settlement", () -> () -> SettlementPoolElement.CODEC);

    private ModStructures() {
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        PLACEMENT_TYPES.register(modEventBus);
        POOL_ELEMENT_TYPES.register(modEventBus);
    }
}
