package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.client.FursuitRenderProvider;
import io.github.mykytovych.furryworld.registry.ModArmorMaterials;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A part of a fursuit. What it does besides protection is in {@link FursuitBonuses}. */
public class FursuitItem extends ArmorItem implements GeoItem {
    /** The same as iron armor. */
    private static final int DURABILITY_FACTOR = 15;

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private final FursuitPart part;

    public FursuitItem(FursuitPart part, Properties properties) {
        super(ModArmorMaterials.FURSUIT, part.armorType(), properties.durability(part.armorType().getDurability(DURABILITY_FACTOR)));
        this.part = part;
    }

    public FursuitPart getPart() {
        return part;
    }

    public static boolean isWearing(LivingEntity entity, FursuitPart part) {
        return entity.getItemBySlot(part.armorType().getSlot()).getItem() instanceof FursuitItem;
    }

    public static boolean isWearingFullSuit(LivingEntity entity) {
        for (FursuitPart part : FursuitPart.values()) {
            if (!isWearing(entity, part)) {
                return false;
            }
        }
        return true;
    }

    /** The other bonuses are attributes, and the game lists them itself. */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (part == FursuitPart.HEAD && ServerConfig.SPEC.isLoaded() && ServerConfig.FURSUIT_NIGHT_VISION.get()) {
            tooltip.add(Component.translatable("tooltip.furry_world.fursuit.night_vision").withStyle(ChatFormatting.BLUE));
        } else if (part == FursuitPart.PAWS) {
            tooltip.add(Component.translatable("tooltip.furry_world.fursuit.quiet_steps").withStyle(ChatFormatting.BLUE));
        }
        tooltip.add(Component.translatable("tooltip.furry_world.fursuit.full_suit").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new FursuitRenderProvider());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", state -> state.setAndContinue(DefaultAnimations.IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }
}
