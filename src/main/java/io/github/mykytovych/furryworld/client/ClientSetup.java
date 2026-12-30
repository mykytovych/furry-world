package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.registry.ModEntities;
import io.github.mykytovych.furryworld.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = FurryWorld.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FOX.get(), FoxRenderer::new);
        event.registerEntityRenderer(ModEntities.WOLF.get(), context -> new VariantMobRenderer<>(context, "wolf", 0.5F));
        event.registerEntityRenderer(ModEntities.DOG.get(), context -> new VariantMobRenderer<>(context, "dog", 0.4F));
        event.registerEntityRenderer(ModEntities.BEAR.get(), context -> new VariantMobRenderer<>(context, "bear", 0.6F));
        event.registerEntityRenderer(ModEntities.MOLE.get(), context -> new VariantMobRenderer<>(context, "mole", 0.45F));
        event.registerEntityRenderer(ModEntities.BEAVER.get(), context -> new VariantMobRenderer<>(context, "beaver", 0.45F));
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DISENCHANTVIL.get(), DisenchantvilScreen::new);
    }
}
