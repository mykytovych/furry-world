package io.github.mykytovych.furryworld.entity.ai;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.jspecify.annotations.Nullable;

/**
 * Targets the nearest visible enemy within the current follow range. The vanilla goal remembers the range from the moment
 * the mob is created, which is before our config value is applied.
 */
public class DetectionTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    public DetectionTargetGoal(Mob mob, Class<T> targetType, @Nullable Predicate<LivingEntity> targetPredicate) {
        super(mob, targetType, true, targetPredicate == null ? null : (target, level) -> targetPredicate.test(target));
    }

    @Override
    protected void findTarget() {
        targetConditions.range(getFollowDistance());
        super.findTarget();
    }
}
