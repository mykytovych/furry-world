package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPoiTypes {
    public static final DeferredRegister<PoiType> TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> SETTLEMENT_STAND = TYPES.register("settlement_stand",
            () -> new PoiType(Set.copyOf(ModBlocks.SETTLEMENT_STAND.get().getStateDefinition().getPossibleStates()), 0, 1));

    private ModPoiTypes() {
    }
}
