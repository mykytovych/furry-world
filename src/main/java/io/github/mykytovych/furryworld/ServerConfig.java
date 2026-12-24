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
        BUILDER.comment("Barbarian wolves. Restart the world after changing the spawn numbers.").push("wolves");
    }

    public static final ModConfigSpec.IntValue WOLF_SPAWN_WEIGHT = BUILDER
            .comment("How often wolves are picked when a monster spawns. A zombie has about 100. 0 turns natural spawning off.")
            .worldRestart()
            .defineInRange("spawn_weight", 60, 0, 1000);

    public static final ModConfigSpec.IntValue WOLF_MIN_PACK_SIZE = BUILDER
            .comment("Smallest pack.")
            .worldRestart()
            .defineInRange("min_pack_size", 2, 1, 16);

    public static final ModConfigSpec.IntValue WOLF_MAX_PACK_SIZE = BUILDER
            .comment("Biggest pack.")
            .worldRestart()
            .defineInRange("max_pack_size", 3, 1, 16);

    public static final ModConfigSpec.IntValue WOLF_DETECTION_RADIUS = BUILDER
            .comment("How far away, in blocks, a wolf notices a player.")
            .defineInRange("detection_radius", 24, 1, 128);

    public static final ModConfigSpec.IntValue WOLF_SETTLEMENT_DISTANCE = BUILDER
            .comment("Wolves do not spawn closer than this many blocks to a settlement stand.")
            .defineInRange("settlement_distance", 64, 0, 128);

    static {
        BUILDER.pop();
        BUILDER.comment("All peaceful residents: foxes, dogs and bears.").push("residents");
    }

    public static final ModConfigSpec.IntValue RESIDENT_HEALING_INTERVAL = BUILDER
            .comment("Outside of combat a resident restores 1 health (half a heart) every this many seconds. 0 turns healing off.")
            .defineInRange("healing_interval", 10, 0, 3600);

    static {
        BUILDER.pop();
        BUILDER.comment("Herder dogs.").push("herders");
    }

    public static final ModConfigSpec.IntValue HERDER_TENDING_RADIUS = BUILDER
            .comment("How far away, in blocks, a herder looks for farm animals.")
            .defineInRange("tending_radius", 16, 1, 64);

    public static final ModConfigSpec.IntValue HERDER_TENDING_INTERVAL = BUILDER
            .comment("How many seconds a herder rests between two animals.")
            .defineInRange("tending_interval", 20, 1, 3600);

    public static final ModConfigSpec.IntValue HERDER_MAX_HERD_SIZE = BUILDER
            .comment("A herder breeds animals only while there are fewer animals of that kind around him. 0 turns breeding off.")
            .defineInRange("max_herd_size", 8, 0, 256);

    public static final ModConfigSpec.IntValue HERDER_FOOD_COUNT = BUILDER
            .comment("How many pieces of food a herder gives to each player once per game day.")
            .defineInRange("food_count", 2, 1, 64);

    static {
        BUILDER.pop();
        BUILDER.comment("Guardian bears.").push("guardians");
    }

    public static final ModConfigSpec.IntValue GUARDIAN_DETECTION_RADIUS = BUILDER
            .comment("How far away, in blocks, a guardian notices hostile mobs.")
            .defineInRange("detection_radius", 24, 1, 128);

    static {
        BUILDER.pop();
        BUILDER.comment("Settlements. Changes of the distances only affect newly generated chunks.").push("settlements");
    }

    public static final ModConfigSpec.IntValue SETTLEMENT_SPACING = BUILDER
            .comment("Average distance between settlements, in chunks. Vanilla villages use 34.")
            .worldRestart()
            .defineInRange("spacing", 18, 4, 4096);

    public static final ModConfigSpec.IntValue SETTLEMENT_SEPARATION = BUILDER
            .comment("Smallest distance between settlements, in chunks. It has to be lower than spacing.")
            .worldRestart()
            .defineInRange("separation", 6, 0, 4095);

    public static final ModConfigSpec.IntValue SETTLEMENT_MAX_HEIGHT_DIFFERENCE = BUILDER
            .comment("A settlement appears only where the ground differs in height by no more than this many blocks.")
            .defineInRange("max_height_difference", 10, 1, 256);

    public static final ModConfigSpec.IntValue SETTLEMENT_RADIUS = BUILDER
            .comment("How far from the stand, in blocks, residents walk. A resident closer than this to a stand joins the settlement.")
            .defineInRange("radius", 32, 8, 128);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }
}
