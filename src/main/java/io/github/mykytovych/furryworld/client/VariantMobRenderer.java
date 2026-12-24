package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.VariantHolder;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Renders a mob that has one model and a texture for each fur color. */
public class VariantMobRenderer<T extends Mob & GeoEntity & VariantHolder<? extends StringRepresentable>> extends GeoEntityRenderer<T> {
    public VariantMobRenderer(EntityRendererProvider.Context context, String name, float shadowRadius) {
        super(context, new Model<>(name));
        this.shadowRadius = shadowRadius;
    }

    private static final class Model<T extends Mob & GeoEntity & VariantHolder<? extends StringRepresentable>> extends DefaultedEntityGeoModel<T> {
        private final String name;

        private Model(String name) {
            super(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, name), "head");
            this.name = name;
        }

        @Override
        public ResourceLocation getTextureResource(T mob) {
            return ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID,
                    "textures/entity/" + name + "/" + mob.getVariant().getSerializedName() + ".png");
        }
    }
}
