package io.github.mykytovych.furryworld;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FurryWorld.MOD_ID)
public final class FurryWorld {
    public static final String MOD_ID = "furry_world";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FurryWorld(IEventBus modEventBus) {
        LOGGER.info("Furry World loaded");
    }
}
