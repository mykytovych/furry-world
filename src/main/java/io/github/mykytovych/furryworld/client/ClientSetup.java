package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.registry.ModEntities;
import io.github.mykytovych.furryworld.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = FurryWorld.MOD_ID, dist = Dist.CLIENT)
public final class ClientSetup {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS = DependentDeferredRegister.createEntityRenderers(FurryWorld.MOD_ID);
    private static final DependentDeferredRegister.MenuScreen SCREENS = DependentDeferredRegister.createMenuScreens(FurryWorld.MOD_ID);

    static {
        RENDERERS.registerRenderer(ModEntities.FOX, FoxRenderer::new);
        RENDERERS.registerRenderer(ModEntities.WOLF, context -> new VariantMobRenderer<>(context, "wolf", 0.5F));
        RENDERERS.registerRenderer(ModEntities.DOG, context -> new VariantMobRenderer<>(context, "dog", 0.4F));
        RENDERERS.registerRenderer(ModEntities.BEAR, context -> new VariantMobRenderer<>(context, "bear", 0.6F));
        RENDERERS.registerRenderer(ModEntities.MOLE, context -> new VariantMobRenderer<>(context, "mole", 0.45F));
        RENDERERS.registerRenderer(ModEntities.BEAVER, context -> new VariantMobRenderer<>(context, "beaver", 0.45F));
        SCREENS.registerScreen(ModMenus.DISENCHANTVIL, DisenchantvilScreen::new);
    }

    public ClientSetup(IEventBus modEventBus) {
        RENDERERS.register(modEventBus);
        SCREENS.register(modEventBus);
    }
}
