package io.github.mykytovych.furryworld;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Gameplay numbers. The server sends them to clients, so both sides always agree. */
public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("Owonite ore generation. Changes only affect newly generated chunks.").push("owonite_ore");
    }

    public static final ModConfigSpec.IntValue OWONITE_VEINS_PER_CHUNK = BUILDER
            .comment("How many veins the game tries to place in each chunk. 0 turns the ore off.")
            .defineInRange("veins_per_chunk", 20, 0, 128);

    public static final ModConfigSpec.IntValue OWONITE_MIN_Y = BUILDER
            .comment("Lowest height of the ore.")
            .defineInRange("min_y", -64, -2032, 2031);

    public static final ModConfigSpec.IntValue OWONITE_MAX_Y = BUILDER
            .comment("Highest height of the ore. It is most common halfway between min_y and max_y.")
            .defineInRange("max_y", 16, -2032, 2031);

    static {
        BUILDER.pop();
        BUILDER.push("owonite_tools");
    }

    public static final ModConfigSpec.DoubleValue PAW_PICKAXE_SPEED_MULTIPLIER = BUILDER
            .comment("Mining speed multiplier of all paw pickaxes compared to other tools of the same mineral.")
            .defineInRange("paw_pickaxe_speed_multiplier", 1.15, 1.0, 10.0);

    static {
        BUILDER.pop();
        BUILDER.comment("UwUnite ore generation. Changes only affect newly generated chunks.").push("uwunite_ore");
    }

    public static final ModConfigSpec.IntValue UWUNITE_VEINS_PER_CHUNK = BUILDER
            .comment("How many veins the game tries to place in each chunk. 0 turns the ore off.")
            .defineInRange("veins_per_chunk", 1, 0, 128);

    public static final ModConfigSpec.IntValue UWUNITE_MIN_Y = BUILDER
            .comment("Lowest height of the ore.")
            .defineInRange("min_y", -64, -2032, 2031);

    public static final ModConfigSpec.IntValue UWUNITE_MAX_Y = BUILDER
            .comment("Highest height of the ore. It is most common halfway between min_y and max_y.")
            .defineInRange("max_y", -24, -2032, 2031);

    static {
        BUILDER.pop();
        BUILDER.push("uwunite_tools");
    }

    public static final ModConfigSpec.IntValue UWUNITE_HEALING_INTERVAL = BUILDER
            .comment("A player with a uwunite tool in the main hand restores 1 health (half a heart) every this many seconds. 0 turns healing off.")
            .defineInRange("healing_interval", 5, 0, 3600);

    static {
        BUILDER.pop();
        BUILDER.comment("ToTonite ore generation, only next to water. Changes only affect newly generated chunks.").push("totonite_ore");
    }

    public static final ModConfigSpec.IntValue TOTONITE_ATTEMPTS_PER_CHUNK = BUILDER
            .comment("How many random places the game checks in each chunk. A vein appears only in those next to water. 0 turns the ore off.")
            .defineInRange("attempts_per_chunk", 60, 0, 1024);

    public static final ModConfigSpec.IntValue TOTONITE_WATER_DISTANCE = BUILDER
            .comment("How close, in blocks, the water has to be to the middle of a vein.")
            .defineInRange("water_distance", 5, 1, 16);

    static {
        BUILDER.pop();
        BUILDER.comment("ToTonite tools get sadder as they wear out, and start crying when they are about to break.").push("totonite_tools");
    }

    public static final ModConfigSpec.DoubleValue SAD_TOOL_SPEED_BONUS = BUILDER
            .comment("How much faster a tool digs right before it starts crying. It grows from 0 as the tool wears out. 0.5 means +50%.")
            .defineInRange("sad_speed_bonus", 0.5, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue SAD_TOOL_CRYING_WEAR = BUILDER
            .comment("A tool cries when it has lost this part of its durability. 1 turns crying off.")
            .defineInRange("crying_wear", 0.75, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SAD_TOOL_CRYING_LAND_SPEED = BUILDER
            .comment("Mining speed multiplier of a crying tool out of water.")
            .defineInRange("crying_land_speed", 0.5, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue SAD_TOOL_CRYING_WATER_SPEED = BUILDER
            .comment("Mining speed multiplier of a crying tool when its owner is underwater. The usual slowdown underwater does not apply either.")
            .defineInRange("crying_water_speed", 2.0, 0.0, 10.0);

    public static final ModConfigSpec.IntValue SAD_TOOL_REPAIR_INTERVAL = BUILDER
            .comment("A tool in the main hand restores 1 durability in water or rain every this many seconds. 0 turns it off.")
            .defineInRange("repair_interval", 5, 0, 3600);

    public static final ModConfigSpec.IntValue SADNESS_DURATION = BUILDER
            .comment("How many seconds an enemy stays sad after a hit. 0 turns it off.")
            .defineInRange("sadness_duration", 4, 0, 3600);

    public static final ModConfigSpec.DoubleValue SADNESS_SLOWNESS = BUILDER
            .comment("How much slower a sad mob or player moves. 0.2 means -20%.")
            .defineInRange("sadness_slowness", 0.2, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SADNESS_WEAKNESS = BUILDER
            .comment("How much weaker a sad mob or player hits. 0.25 means -25%.")
            .defineInRange("sadness_weakness", 0.25, 0.0, 1.0);

    static {
        BUILDER.pop();
        BUILDER.comment("The disenchantvil moves an enchantment to a book for experience levels.",
                "Price = base_cost + power_cost * power + rarity_cost * (rarity - 1). Power is the enchanting table level where the enchantment",
                "starts to appear (45 for Sharpness V, 25 for Mending), rarity is 1 for common, 2, 4 or 8 for the rarest.").push("disenchantvil");
    }

    public static final ModConfigSpec.IntValue DISENCHANTVIL_BASE_COST = BUILDER
            .comment("Levels that every enchantment costs.")
            .defineInRange("base_cost", 2, 0, 1000);

    public static final ModConfigSpec.DoubleValue DISENCHANTVIL_POWER_COST = BUILDER
            .comment("Levels for each point of power. 0 makes strong enchantments as cheap as weak ones.")
            .defineInRange("power_cost", 0.3, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue DISENCHANTVIL_RARITY_COST = BUILDER
            .comment("Levels for each point of rarity above common.")
            .defineInRange("rarity_cost", 2.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue DISENCHANTVIL_MAX_COST = BUILDER
            .comment("No enchantment costs more levels than this.")
            .defineInRange("max_cost", 30, 0, 1000);

    public static final ModConfigSpec.DoubleValue DISENCHANTVIL_WEAR_CHANCE = BUILDER
            .comment("The chance that a use chips the block, like a vanilla anvil. 0 makes it last forever.")
            .defineInRange("wear_chance", 0.12, 0.0, 1.0);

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
        BUILDER.comment("Camps of barbarian wolves. Changes of the distances only affect newly generated chunks.").push("wolf_camps");
    }

    public static final ModConfigSpec.IntValue WOLF_CAMP_SPACING = BUILDER
            .comment("Average distance between camps, in chunks. There are fewer of them, because many places do not fit.")
            .worldRestart()
            .defineInRange("spacing", 14, 4, 4096);

    public static final ModConfigSpec.IntValue WOLF_CAMP_SEPARATION = BUILDER
            .comment("Smallest distance between camps, in chunks. It has to be lower than spacing.")
            .worldRestart()
            .defineInRange("separation", 5, 0, 4095);

    public static final ModConfigSpec.IntValue WOLF_CAMP_AVOIDED_DISTANCE = BUILDER
            .comment("How many chunks a camp keeps away from settlements and villages.")
            .worldRestart()
            .defineInRange("avoided_distance", 6, 0, 16);

    public static final ModConfigSpec.IntValue WOLF_CAMP_MAX_HEIGHT_DIFFERENCE = BUILDER
            .comment("A camp appears only where the ground differs in height by no more than this many blocks.")
            .defineInRange("max_height_difference", 8, 1, 256);

    public static final ModConfigSpec.IntValue WOLF_CAMP_RADIUS = BUILDER
            .comment("How far, in blocks, a wolf of a camp walks from his tent. When he chases somebody, he goes farther and then comes back.")
            .defineInRange("radius", 16, 4, 64);

    static {
        BUILDER.pop();
        BUILDER.comment("All peaceful residents.").push("residents");
    }

    public static final ModConfigSpec.IntValue RESIDENT_HEALING_INTERVAL = BUILDER
            .comment("Outside of combat a resident restores 1 health (half a heart) every this many seconds. 0 turns healing off.")
            .defineInRange("healing_interval", 10, 0, 3600);

    public static final ModConfigSpec.IntValue RESIDENT_DANGER_RADIUS = BUILDER
            .comment("Everybody except grown bears hides in a house when a wolf is closer than this many blocks.")
            .defineInRange("danger_radius", 20, 0, 64);

    public static final ModConfigSpec.IntValue RESIDENT_FLEE_RADIUS = BUILDER
            .comment("Everybody except grown bears runs away from a wolf they can see closer than this many blocks, even out of a house. 0 turns this off.")
            .defineInRange("flee_radius", 8, 0, 64);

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
            .comment("A small settlement appears only where the ground differs in height by no more than this many blocks. Bigger ones may use more.")
            .defineInRange("max_height_difference", 10, 1, 256);

    public static final ModConfigSpec.DoubleValue SETTLEMENT_SMALL_CHANCE = BUILDER
            .comment("How many of the settlements are small. Where the ground is too uneven for a bigger one, a small one may appear too.")
            .defineInRange("small_chance", 0.3, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SETTLEMENT_LARGE_CHANCE = BUILDER
            .comment("How many of the settlements are large. The rest are medium.")
            .defineInRange("large_chance", 0.3, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SETTLEMENT_FORGE_CHANCE = BUILDER
            .comment("How many of the medium settlements have a forge with a disenchantvil. Large ones always have it, small ones never do.")
            .defineInRange("forge_chance", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.IntValue SETTLEMENT_RADIUS = BUILDER
            .comment("Size of the smallest settlement: how far from the stand, in blocks, residents walk. Beds under a roof make it bigger.")
            .defineInRange("radius", 32, 8, 128);

    public static final ModConfigSpec.IntValue SETTLEMENT_EXPANSION = BUILDER
            .comment("A bed under a roof inside a settlement moves its border at least this many blocks beyond the bed.")
            .defineInRange("expansion", 16, 0, 64);

    public static final ModConfigSpec.IntValue SETTLEMENT_MAX_RADIUS = BUILDER
            .comment("A settlement cannot get bigger than this.")
            .defineInRange("max_radius", 96, 8, 128);

    public static final ModConfigSpec.IntValue SETTLEMENT_MAX_RESIDENTS = BUILDER
            .comment("No cubs are born in a settlement with this many residents. 0 turns births off.")
            .defineInRange("max_residents", 40, 0, 1000);

    public static final ModConfigSpec.IntValue BIRTH_INTERVAL = BUILDER
            .comment("While a settlement has a free bed under a roof, a cub is born there about every this many seconds.")
            .defineInRange("birth_interval", 300, 1, 86400);

    public static final ModConfigSpec.IntValue CUB_GROWTH_TIME = BUILDER
            .comment("How many seconds it takes a cub to grow up. A game day has 1200.")
            .defineInRange("cub_growth_time", 1200, 1, 86400);

    public static final ModConfigSpec.IntValue CUB_FOX_WEIGHT = BUILDER
            .comment("How often a cub is a fox compared to the others.")
            .defineInRange("cub_fox_weight", 5, 0, 1000);

    public static final ModConfigSpec.IntValue CUB_DOG_WEIGHT = BUILDER
            .comment("How often a cub is a dog.")
            .defineInRange("cub_dog_weight", 3, 0, 1000);

    public static final ModConfigSpec.IntValue CUB_BEAR_WEIGHT = BUILDER
            .comment("How often a cub is a bear.")
            .defineInRange("cub_bear_weight", 2, 0, 1000);

    public static final ModConfigSpec.IntValue CUB_MOLE_WEIGHT = BUILDER
            .comment("How often a cub is a mole.")
            .defineInRange("cub_mole_weight", 2, 0, 1000);

    public static final ModConfigSpec.IntValue CUB_BEAVER_WEIGHT = BUILDER
            .comment("How often a cub is a beaver.")
            .defineInRange("cub_beaver_weight", 2, 0, 1000);

    static {
        BUILDER.pop();
        BUILDER.comment("Barbarian raids on settlements. The game rules doMobSpawning and disableRaids turn them off too.").push("raids");
    }

    public static final ModConfigSpec.DoubleValue RAID_NIGHT_CHANCE = BUILDER
            .comment("Chance that a settlement is raided in a night a player spends there. 0 turns raids off.")
            .defineInRange("night_chance", 0.25, 0.0, 1.0);

    public static final ModConfigSpec.IntValue RAID_PLAYER_RADIUS = BUILDER
            .comment("A raid starts only when a player is closer than this many blocks to the stand.")
            .defineInRange("player_radius", 48, 1, 128);

    public static final ModConfigSpec.IntValue RAID_SPAWN_DISTANCE = BUILDER
            .comment("How far from the stand, in blocks, the pack appears. Around a big settlement it appears farther away.")
            .defineInRange("spawn_distance", 48, 16, 96);

    public static final ModConfigSpec.IntValue RAID_MIN_WOLVES = BUILDER
            .comment("Smallest number of wolves in a raid.")
            .defineInRange("min_wolves", 4, 1, 32);

    public static final ModConfigSpec.IntValue RAID_MAX_WOLVES = BUILDER
            .comment("Biggest number of wolves in a raid.")
            .defineInRange("max_wolves", 6, 1, 32);

    public static final ModConfigSpec.IntValue RAID_MAX_DURATION = BUILDER
            .comment("After this many seconds the wolves give up. Nobody gets points for such a raid.")
            .defineInRange("max_duration", 600, 60, 3600);

    static {
        BUILDER.pop();
        BUILDER.comment("Foxes that travel with players.").push("companions");
    }

    public static final ModConfigSpec.IntValue COMPANION_LOOT_RADIUS = BUILDER
            .comment("A companion picks up items closer than this many blocks to his player. 0 turns this off.")
            .defineInRange("loot_radius", 10, 0, 32);

    static {
        BUILDER.pop();
        BUILDER.comment("What the parts of a fursuit do. Take a part off and put it on again after changing the numbers.").push("fursuit");
    }

    public static final ModConfigSpec.BooleanValue FURSUIT_NIGHT_VISION = BUILDER
            .comment("Whether the head gives night vision.")
            .define("night_vision", true);

    public static final ModConfigSpec.DoubleValue FURSUIT_FALL_PROTECTION = BUILDER
            .comment("How much of the fall damage the body with the tail takes away. 1 means all of it.")
            .defineInRange("fall_protection", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue FURSUIT_SPEED_BONUS = BUILDER
            .comment("How much faster the legs make a player. 0.1 means 10%.")
            .defineInRange("speed_bonus", 0.1, 0.0, 2.0);

    public static final ModConfigSpec.DoubleValue FURSUIT_STEP_VOLUME = BUILDER
            .comment("Volume of steps in the paws compared to usual ones. Sculk sensors and wardens never notice them.")
            .defineInRange("step_volume", 0.2, 0.0, 1.0);

    static {
        BUILDER.pop();
        BUILDER.comment("Reputation of players in settlements.").push("reputation");
    }

    public static final ModConfigSpec.IntValue REPUTATION_REQUEST = BUILDER
            .comment("Points for a completed request from the stand.")
            .defineInRange("request", 10, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_WOLF_KILL = BUILDER
            .comment("Points for killing a wolf near a settlement.")
            .defineInRange("wolf_kill", 3, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_WOLF_KILL_RADIUS = BUILDER
            .comment("How far from the stand, in blocks, killed wolves count. They do not spawn closer than wolves.settlement_distance.")
            .defineInRange("wolf_kill_radius", 96, 0, 256);

    public static final ModConfigSpec.IntValue REPUTATION_RAID_REPELLED = BUILDER
            .comment("Points for a repelled raid. Every player who hurt at least one of the wolves gets them.")
            .defineInRange("raid_repelled", 20, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_STOLEN_SACK = BUILDER
            .comment("Points for every stolen sack brought back to a stand. Wolves sometimes drop them.")
            .defineInRange("stolen_sack", 5, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_RESIDENT_HIT = BUILDER
            .comment("Points lost for hitting a resident.")
            .defineInRange("resident_hit", 10, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_RESIDENT_KILL = BUILDER
            .comment("Points lost for killing a resident.")
            .defineInRange("resident_kill", 50, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_THEFT = BUILDER
            .comment("Points lost for every kind of item taken from a settlement chest.")
            .defineInRange("theft", 5, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_BLOCK_BREAK = BUILDER
            .comment("Points lost for breaking a block of a settlement building.")
            .defineInRange("block_break", 2, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_DAILY_RECOVERY = BUILDER
            .comment("How many points a negative reputation gets back each game day.")
            .defineInRange("daily_recovery", 1, 0, 1000);

    public static final ModConfigSpec.IntValue REPUTATION_ACQUAINTANCE = BUILDER
            .comment("Points needed to become an acquaintance.")
            .defineInRange("acquaintance", 25, 1, 10000);

    public static final ModConfigSpec.IntValue REPUTATION_FRIEND = BUILDER
            .comment("Points needed to become a friend.")
            .defineInRange("friend", 60, 1, 10000);

    public static final ModConfigSpec.IntValue REPUTATION_FAMILY = BUILDER
            .comment("Points needed to become one of their own.")
            .defineInRange("family", 120, 1, 10000);

    public static final ModConfigSpec.IntValue REQUESTS_PER_DAY = BUILDER
            .comment("How many requests each player gets in a settlement every game day.")
            .defineInRange("requests_per_day", 3, 0, 5);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }
}
