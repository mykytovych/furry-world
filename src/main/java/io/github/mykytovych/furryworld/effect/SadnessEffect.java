package io.github.mykytovych.furryworld.effect;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Makes its victim slower and weaker.
 * Vanilla effects keep these numbers from registration, when the config is not loaded yet, so this one adds them itself.
 */
public class SadnessEffect extends MobEffect {
    private static final ResourceLocation MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "effect.sadness");
    private static final int COLOR = 0x2BCB9F;

    public SadnessEffect() {
        super(MobEffectCategory.HARMFUL, COLOR);
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributes, int amplifier) {
        reduce(attributes, Attributes.MOVEMENT_SPEED, ServerConfig.SADNESS_SLOWNESS.get());
        reduce(attributes, Attributes.ATTACK_DAMAGE, ServerConfig.SADNESS_WEAKNESS.get());
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        remove(attributes, Attributes.MOVEMENT_SPEED);
        remove(attributes, Attributes.ATTACK_DAMAGE);
    }

    private static void reduce(AttributeMap attributes, Holder<Attribute> attribute, double part) {
        AttributeInstance instance = attributes.getInstance(attribute);
        if (instance != null) {
            instance.addOrReplacePermanentModifier(
                    new AttributeModifier(MODIFIER_ID, -part, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void remove(AttributeMap attributes, Holder<Attribute> attribute) {
        AttributeInstance instance = attributes.getInstance(attribute);
        if (instance != null) {
            instance.removeModifier(MODIFIER_ID);
        }
    }
}
