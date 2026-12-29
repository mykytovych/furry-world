package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/** What each part of a fursuit does. Wolves look for the full suit themselves. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class FursuitBonuses {
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "fursuit");
    private static final int NIGHT_VISION_TICKS = 300;
    /** The game starts to flicker when 200 ticks are left, so the effect is renewed before that. */
    private static final int NIGHT_VISION_RENEWAL = 220;
    private static final String STEP_SOUND_SUFFIX = ".step";

    private FursuitBonuses() {
    }

    /** The numbers come from the config, which is not there yet when items are registered. */
    @SubscribeEvent
    static void addAttributes(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof FursuitItem item) || !ServerConfig.SPEC.isLoaded()) {
            return;
        }
        if (item.getPart() == FursuitPart.BODY) {
            addMultiplier(event, Attributes.FALL_DAMAGE_MULTIPLIER, -ServerConfig.FURSUIT_FALL_PROTECTION.get(), item.getPart().armorType().getSlot());
        } else if (item.getPart() == FursuitPart.LEGS) {
            addMultiplier(event, Attributes.MOVEMENT_SPEED, ServerConfig.FURSUIT_SPEED_BONUS.get(), item.getPart().armorType().getSlot());
        }
    }

    private static void addMultiplier(ItemAttributeModifierEvent event, Holder<Attribute> attribute, double amount, EquipmentSlot slot) {
        if (amount != 0) {
            event.addModifier(attribute, new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                    EquipmentSlotGroup.bySlot(slot));
        }
    }

    @SubscribeEvent
    static void renewNightVision(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !ServerConfig.FURSUIT_NIGHT_VISION.get() || !FursuitItem.isWearing(player, FursuitPart.HEAD)) {
            return;
        }
        MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
        if (effect == null || isFromFursuit(effect) && effect.endsWithin(NIGHT_VISION_RENEWAL)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, true, false, false));
        }
    }

    @SubscribeEvent
    static void stopNightVision(LivingEquipmentChangeEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.getSlot() == EquipmentSlot.HEAD && event.getFrom().getItem() instanceof FursuitItem
                && !FursuitItem.isWearing(entity, FursuitPart.HEAD) && isFromFursuit(entity.getEffect(MobEffects.NIGHT_VISION))) {
            entity.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    /** Night vision from a potion shows an icon and stays when the head is taken off. */
    private static boolean isFromFursuit(@Nullable MobEffectInstance effect) {
        return effect != null && effect.isAmbient() && !effect.showIcon() && effect.endsWithin(NIGHT_VISION_TICKS);
    }

    /** Steps that others hear. The event does not tell who makes them, but they sound exactly where the player stands. */
    @SubscribeEvent
    static void quietSteps(PlayLevelSoundEvent.AtPosition event) {
        if (isStep(event) && event.getLevel().players().stream().anyMatch(
                player -> player.position().equals(event.getPosition()) && FursuitItem.isWearing(player, FursuitPart.PAWS))) {
            makeQuiet(event);
        }
    }

    /** Steps that players hear from themselves. */
    @SubscribeEvent
    static void quietOwnSteps(PlayLevelSoundEvent.AtEntity event) {
        if (isStep(event) && event.getEntity() instanceof Player player && FursuitItem.isWearing(player, FursuitPart.PAWS)) {
            makeQuiet(event);
        }
    }

    private static boolean isStep(PlayLevelSoundEvent event) {
        return event.getSource() == SoundSource.PLAYERS && event.getSound() != null
                && event.getSound().value().location().getPath().endsWith(STEP_SOUND_SUFFIX);
    }

    private static void makeQuiet(PlayLevelSoundEvent event) {
        event.setNewVolume(event.getNewVolume() * ServerConfig.FURSUIT_STEP_VOLUME.get().floatValue());
    }

    /** Sculk sensors and wardens do not feel the steps at all. */
    @SubscribeEvent
    static void hideStepsFromSculk(VanillaGameEvent event) {
        if (event.getVanillaEvent().is(GameEvent.STEP.key()) && event.getCause() instanceof LivingEntity entity
                && FursuitItem.isWearing(entity, FursuitPart.PAWS)) {
            event.setCanceled(true);
        }
    }
}
