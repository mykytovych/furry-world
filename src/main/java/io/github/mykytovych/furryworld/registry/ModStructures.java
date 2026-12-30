package io.github.mykytovych.furryworld.registry;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.worldgen.SettlementPlacement;
import io.github.mykytovych.furryworld.worldgen.SettlementPoolElement;
import io.github.mykytovych.furryworld.worldgen.SettlementStructure;
import io.github.mykytovych.furryworld.worldgen.SettlementStyleProcessor;
import io.github.mykytovych.furryworld.worldgen.WolfCampPlacement;
import io.github.mykytovych.furryworld.worldgen.WolfCampStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {
    private static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, FurryWorld.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends StructurePlacement>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, FurryWorld.MOD_ID);
    private static final DeferredRegister<StructurePoolElementType<?>> POOL_ELEMENT_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_POOL_ELEMENT, FurryWorld.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSOR_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, FurryWorld.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<SettlementStructure>> SETTLEMENT =
            TYPES.register("settlement", () -> () -> SettlementStructure.CODEC);

    public static final DeferredHolder<StructureType<?>, StructureType<WolfCampStructure>> WOLF_CAMP =
            TYPES.register("wolf_camp", () -> () -> WolfCampStructure.CODEC);

    public static final DeferredHolder<MapCodec<? extends StructurePlacement>, MapCodec<SettlementPlacement>> SETTLEMENT_PLACEMENT =
            PLACEMENT_TYPES.register("settlement", () -> SettlementPlacement.CODEC);

    public static final DeferredHolder<MapCodec<? extends StructurePlacement>, MapCodec<WolfCampPlacement>> WOLF_CAMP_PLACEMENT =
            PLACEMENT_TYPES.register("wolf_camp", () -> WolfCampPlacement.CODEC);

    public static final DeferredHolder<StructurePoolElementType<?>, StructurePoolElementType<SettlementPoolElement>> SETTLEMENT_POOL_ELEMENT =
            POOL_ELEMENT_TYPES.register("settlement", () -> () -> SettlementPoolElement.CODEC);

    public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<SettlementStyleProcessor>> SETTLEMENT_STYLE_PROCESSOR =
            PROCESSOR_TYPES.register("settlement_style", () -> SettlementStyleProcessor.CODEC);

    private ModStructures() {
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        PLACEMENT_TYPES.register(modEventBus);
        POOL_ELEMENT_TYPES.register(modEventBus);
        PROCESSOR_TYPES.register(modEventBus);
    }
}
