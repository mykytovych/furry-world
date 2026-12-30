package io.github.mykytovych.furryworld.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Lets advancements wait for a {@link Deed}. */
public class DeedTrigger extends SimpleCriterionTrigger<DeedTrigger.Instance> {
    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, Deed deed) {
        trigger(player, instance -> instance.deed == deed);
    }

    public record Instance(Optional<Holder<LootItemCondition>> player, Deed deed) implements SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Deed.CODEC.fieldOf("deed").forGetter(Instance::deed)
        ).apply(instance, Instance::new));
    }
}
