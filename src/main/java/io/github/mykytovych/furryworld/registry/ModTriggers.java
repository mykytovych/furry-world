package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.advancement.DeedTrigger;
import io.github.mykytovych.furryworld.advancement.ReputationTrigger;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, FurryWorld.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, DeedTrigger> DEED = TYPES.register("deed", DeedTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ReputationTrigger> REPUTATION = TYPES.register("reputation", ReputationTrigger::new);

    private ModTriggers() {
    }
}
