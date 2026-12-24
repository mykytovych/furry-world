package io.github.mykytovych.furryworld;

import com.mojang.logging.LogUtils;
import io.github.mykytovych.furryworld.registry.ModBiomeModifiers;
import io.github.mykytovych.furryworld.registry.ModBlocks;
import io.github.mykytovych.furryworld.registry.ModCreativeTabs;
import io.github.mykytovych.furryworld.registry.ModEntities;
import io.github.mykytovych.furryworld.registry.ModItems;
import io.github.mykytovych.furryworld.registry.ModPlacementModifiers;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import io.github.mykytovych.furryworld.registry.ModStructures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(FurryWorld.MOD_ID)
public final class FurryWorld {
    public static final String MOD_ID = "furry_world";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FurryWorld(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModPlacementModifiers.TYPES.register(modEventBus);
        ModBiomeModifiers.SERIALIZERS.register(modEventBus);
        ModPoiTypes.TYPES.register(modEventBus);
        ModStructures.register(modEventBus);
        modEventBus.addListener(ModEntities::createAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }
}
