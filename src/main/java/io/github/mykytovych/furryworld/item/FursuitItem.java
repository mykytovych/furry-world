package io.github.mykytovych.furryworld.item;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.constant.DefaultAnimations;
import com.geckolib.util.GeckoLibUtil;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.client.FursuitRenderProvider;
import io.github.mykytovych.furryworld.registry.ModArmorMaterials;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** A part of a fursuit. What it does besides protection is in {@link FursuitBonuses}. */
public class FursuitItem extends Item implements GeoItem {

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private final FursuitPart part;

    public FursuitItem(FursuitPart part, Properties properties) {
        super(properties.humanoidArmor(ModArmorMaterials.FURSUIT, part.armorType()));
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
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (part == FursuitPart.HEAD && ServerConfig.SPEC.isLoaded() && ServerConfig.FURSUIT_NIGHT_VISION.get()) {
            tooltip.accept(Component.translatable("tooltip.furry_world.fursuit.night_vision").withStyle(ChatFormatting.BLUE));
        } else if (part == FursuitPart.PAWS) {
            tooltip.accept(Component.translatable("tooltip.furry_world.fursuit.quiet_steps").withStyle(ChatFormatting.BLUE));
        }
        tooltip.accept(Component.translatable("tooltip.furry_world.fursuit.full_suit").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new FursuitRenderProvider());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("idle", state -> state.setAndContinue(DefaultAnimations.IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }
}
