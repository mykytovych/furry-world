package io.github.mykytovych.furryworld.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import java.util.Optional;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Lets advancements wait for a reputation level. */
public class ReputationTrigger extends SimpleCriterionTrigger<ReputationTrigger.Instance> {
    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, ReputationLevel level) {
        trigger(player, instance -> instance.matches(level));
    }

    public record Instance(Optional<Holder<LootItemCondition>> player, ReputationLevel level) implements SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Instance::player),
                ReputationLevel.CODEC.fieldOf("level").forGetter(Instance::level)
        ).apply(instance, Instance::new));

        /** A better level counts too, but only a real enemy is an enemy. */
        private boolean matches(ReputationLevel reached) {
            return level == ReputationLevel.ENEMY ? reached == level : reached.compareTo(level) >= 0;
        }
    }
}
