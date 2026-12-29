package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.registry.ModItems;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

/** The four parts of a fursuit, in the order in which settlements share their patterns. */
public enum FursuitPart {
    PAWS("paws", ArmorType.BOOTS, ReputationLevel.ACQUAINTANCE),
    LEGS("legs", ArmorType.LEGGINGS, ReputationLevel.FRIEND),
    BODY("body", ArmorType.CHESTPLATE, ReputationLevel.FRIEND),
    HEAD("head", ArmorType.HELMET, ReputationLevel.FAMILY);

    private final String name;
    private final ArmorType armorType;
    private final ReputationLevel level;

    FursuitPart(String name, ArmorType armorType, ReputationLevel level) {
        this.name = name;
        this.armorType = armorType;
        this.level = level;
    }

    public String itemName() {
        return "fursuit_" + name;
    }

    public ArmorType armorType() {
        return armorType;
    }

    /** The reputation a player needs to get the pattern. */
    public ReputationLevel level() {
        return level;
    }

    public Item pattern() {
        return ModItems.FURSUIT_PATTERNS.get(this).get();
    }
}
