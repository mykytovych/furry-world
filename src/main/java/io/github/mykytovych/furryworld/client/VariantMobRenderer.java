package io.github.mykytovych.furryworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.mykytovych.furryworld.FurryWorld;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.VariantHolder;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Renders a mob that has one model and a texture for each fur color. */
public class VariantMobRenderer<T extends Mob & GeoEntity & VariantHolder<? extends StringRepresentable>> extends GeoEntityRenderer<T> {
    private static final String HEAD_BONE = "head";
    private static final List<String> TOOL_BONES = List.of("crook", "satchel", "halberd", "tool");
    private static final float CUB_HEAD_SCALE = 1.5F;

    public VariantMobRenderer(EntityRendererProvider.Context context, String name, float shadowRadius) {
        super(context, new Model<>(name));
        this.shadowRadius = shadowRadius;
    }

    /** A cub is a small adult with a big head. */
    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, T mob, BakedGeoModel model, boolean isReRender,
            float partialTick, int packedLight, int packedOverlay) {
        float scale = mob.getAgeScale();
        super.scaleModelForRender(widthScale * scale, heightScale * scale, poseStack, mob, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    @Override
    public void preRender(PoseStack poseStack, T mob, BakedGeoModel model, @Nullable MultiBufferSource bufferSource,
            @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, mob, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        float headScale = mob.isBaby() ? CUB_HEAD_SCALE : 1.0F;
        model.getBone(HEAD_BONE).ifPresent(bone -> bone.updateScale(headScale, headScale, headScale));
        // Tools are for those who work.
        TOOL_BONES.forEach(name -> model.getBone(name).ifPresent(bone -> bone.setHidden(mob.isBaby())));
    }

    private static final class Model<T extends Mob & GeoEntity & VariantHolder<? extends StringRepresentable>> extends DefaultedEntityGeoModel<T> {
        private final String name;

        private Model(String name) {
            super(ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID, name), HEAD_BONE);
            this.name = name;
        }

        @Override
        public ResourceLocation getTextureResource(T mob) {
            return ResourceLocation.fromNamespaceAndPath(FurryWorld.MOD_ID,
                    "textures/entity/" + name + "/" + mob.getVariant().getSerializedName() + ".png");
        }
    }
}
