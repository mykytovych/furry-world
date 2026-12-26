package io.github.mykytovych.furryworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.mykytovych.furryworld.entity.FoxEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;

/** A fox carries a backpack only while he travels with a player. */
public class FoxRenderer extends VariantMobRenderer<FoxEntity> {
    private static final String BACKPACK_BONE = "backpack";

    public FoxRenderer(EntityRendererProvider.Context context) {
        super(context, "fox", 0.4F);
    }

    @Override
    public void preRender(PoseStack poseStack, FoxEntity fox, BakedGeoModel model, @Nullable MultiBufferSource bufferSource,
            @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, fox, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        model.getBone(BACKPACK_BONE).ifPresent(bone -> bone.setHidden(!fox.isCompanion()));
    }
}
