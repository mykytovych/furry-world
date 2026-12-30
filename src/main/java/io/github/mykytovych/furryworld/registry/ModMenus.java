package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.menu.DisenchantvilMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(Registries.MENU, FurryWorld.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<DisenchantvilMenu>> DISENCHANTVIL = TYPES.register("disenchantvil",
            () -> new MenuType<>(DisenchantvilMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }
}
