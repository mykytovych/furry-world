package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = FurryWorld.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FOX.get(), context -> new VariantMobRenderer<>(context, "fox", 0.4F));
        event.registerEntityRenderer(ModEntities.WOLF.get(), context -> new VariantMobRenderer<>(context, "wolf", 0.5F));
        event.registerEntityRenderer(ModEntities.DOG.get(), context -> new VariantMobRenderer<>(context, "dog", 0.4F));
        event.registerEntityRenderer(ModEntities.BEAR.get(), context -> new VariantMobRenderer<>(context, "bear", 0.6F));
    }
}
