package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.item.FursuitItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** All parts of a fursuit share one model. */
public class FursuitRenderProvider implements GeoRenderProvider {
    @Nullable
    private GeoArmorRenderer<FursuitItem> renderer;

    @Override
    public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T entity, ItemStack stack,
            @Nullable EquipmentSlot slot, @Nullable HumanoidModel<T> original) {
        if (renderer == null) {
            renderer = new GeoArmorRenderer<>(new FursuitModel());
        }
        return renderer;
    }

    private static class FursuitModel extends DefaultedGeoModel<FursuitItem> {
        FursuitModel() {
            super(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "fursuit"));
        }

        @Override
        protected String subtype() {
            return "armor";
        }
    }
}
