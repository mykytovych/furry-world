package io.github.mykytovych.furryworld.client;

import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.item.FursuitItem;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** All parts of a fursuit share one model. */
public class FursuitRenderProvider implements GeoRenderProvider {
    @Nullable
    private GeoArmorRenderer<FursuitItem, HumanoidRenderState> renderer;

    @Override
    public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack stack, EquipmentSlot slot) {
        if (renderer == null) {
            renderer = new GeoArmorRenderer<>(new FursuitModel());
        }
        return renderer;
    }

    private static class FursuitModel extends DefaultedGeoModel<FursuitItem> {
        FursuitModel() {
            super(Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "fursuit"));
        }

        @Override
        protected String subtype() {
            return "armor";
        }
    }
}
