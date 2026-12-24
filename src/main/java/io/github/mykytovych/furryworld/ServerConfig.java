package io.github.mykytovych.furryworld;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Gameplay numbers. The server sends them to clients, so both sides always agree. */
public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("Owonite ore generation. Changes only affect newly generated chunks.").push("owonite_ore");
    }

    public static final ModConfigSpec.IntValue ORE_VEINS_PER_CHUNK = BUILDER
            .comment("How many veins the game tries to place in each chunk. 0 turns the ore off.")
            .defineInRange("veins_per_chunk", 20, 0, 128);

    public static final ModConfigSpec.IntValue ORE_MIN_Y = BUILDER
            .comment("Lowest height of the ore.")
            .defineInRange("min_y", -64, -2032, 2031);

    public static final ModConfigSpec.IntValue ORE_MAX_Y = BUILDER
            .comment("Highest height of the ore. It is most common halfway between min_y and max_y.")
            .defineInRange("max_y", 16, -2032, 2031);

    static {
        BUILDER.pop();
        BUILDER.push("owonite_tools");
    }

    public static final ModConfigSpec.DoubleValue PAW_PICKAXE_SPEED_MULTIPLIER = BUILDER
            .comment("Mining speed multiplier of the paw pickaxe compared to the other owonite tools.")
            .defineInRange("paw_pickaxe_speed_multiplier", 1.15, 1.0, 10.0);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }
}
