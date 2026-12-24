package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.entity.FoxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FoxRenderer extends GeoEntityRenderer<FoxEntity> {
    public FoxRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.4F;
    }

    private static final class Model extends DefaultedEntityGeoModel<FoxEntity> {
        private Model() {
            super(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, "fox"), "head");
        }

        @Override
        public ResourceLocation getTextureResource(FoxEntity fox) {
            return ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID,
                    "textures/entity/fox/" + fox.getVariant().getSerializedName() + ".png");
        }
    }
}
