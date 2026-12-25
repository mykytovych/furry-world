package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.block.SettlementStandBlock;
import io.github.mykytovych.furryworld.block.StandPart;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPoiTypes {
    public static final DeferredRegister<PoiType> TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> SETTLEMENT_STAND = TYPES.register("settlement_stand",
            () -> new PoiType(findMainStandStates(), 0, 1));

    private ModPoiTypes() {
    }

    private static Set<BlockState> findMainStandStates() {
        return ModBlocks.SETTLEMENT_STAND.get().getStateDefinition().getPossibleStates().stream()
                .filter(state -> state.getValue(SettlementStandBlock.PART) == StandPart.MAIN)
                .collect(Collectors.toUnmodifiableSet());
    }
}
