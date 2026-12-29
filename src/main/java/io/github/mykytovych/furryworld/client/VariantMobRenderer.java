package io.github.mykytovych.furryworld.client;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.constant.DefaultAnimations;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.entity.VariantMob;
import java.util.List;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** Renders a mob that has one model and a texture for each fur color. */
public class VariantMobRenderer<T extends Mob & GeoEntity & VariantMob<? extends StringRepresentable>, R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<T, R> {
    private static final String HEAD_BONE = "head";
    private static final List<String> TOOL_BONES = List.of("crook", "satchel", "halberd", "tool");
    private static final float CUB_HEAD_SCALE = 1.5F;
    private static final DataTicket<String> VARIANT = DataTicket.create(FurryWorld.MOD_ID + ":variant", String.class);

    public VariantMobRenderer(EntityRendererProvider.Context context, String name, float shadowRadius) {
        super(context, new Model<>(name));
        this.shadowRadius = shadowRadius;
    }

    @Override
    public void addRenderData(T mob, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(VARIANT, mob.getVariant().getSerializedName());
    }

    /** A cub is a small adult with a big head. */
    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPass, float widthScale, float heightScale) {
        float scale = renderPass.renderState().ageScale;
        super.scaleModelForRender(renderPass, widthScale * scale, heightScale * scale);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPass, BoneSnapshots bones) {
        DefaultAnimations.hardcodedHeadRotation(renderPass, bones, HEAD_BONE);
        boolean cub = renderPass.renderState().isBaby;
        if (cub) {
            bones.ifPresent(HEAD_BONE, bone -> bone.setScale(CUB_HEAD_SCALE, CUB_HEAD_SCALE, CUB_HEAD_SCALE));
        }
        // Tools are for those who work.
        TOOL_BONES.forEach(name -> setHidden(bones, name, cub));
    }

    protected static void setHidden(BoneSnapshots bones, String name, boolean hidden) {
        bones.ifPresent(name, bone -> bone.skipRender(hidden).skipChildrenRender(hidden));
    }

    private static final class Model<T extends Mob & GeoEntity> extends DefaultedEntityGeoModel<T> {
        private final String name;

        private Model(String name) {
            super(Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, name));
            this.name = name;
        }

        @Override
        public Identifier getTextureResource(GeoRenderState renderState) {
            return Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID,
                    "textures/entity/" + name + "/" + renderState.getGeckolibData(VARIANT) + ".png");
        }
    }
}
