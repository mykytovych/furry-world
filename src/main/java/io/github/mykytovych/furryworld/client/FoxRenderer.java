package io.github.mykytovych.furryworld.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.entity.FoxEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

/** A fox carries a backpack only while he travels with a player. */
public class FoxRenderer<R extends LivingEntityRenderState & GeoRenderState> extends VariantMobRenderer<FoxEntity, R> {
    private static final String BACKPACK_BONE = "backpack";
    private static final DataTicket<Boolean> COMPANION = DataTicket.create(FurryWorld.MOD_ID + ":companion", Boolean.class);

    public FoxRenderer(EntityRendererProvider.Context context) {
        super(context, "fox", 0.4F);
    }

    @Override
    public void addRenderData(FoxEntity fox, @Nullable Void relatedObject, R renderState, float partialTick) {
        super.addRenderData(fox, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(COMPANION, fox.isCompanion());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(renderPass, bones);
        setHidden(bones, BACKPACK_BONE, !renderPass.renderState().getOrDefaultGeckolibData(COMPANION, false));
    }
}
