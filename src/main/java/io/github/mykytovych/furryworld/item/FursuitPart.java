package io.github.mykytovych.furryworld.item;

import io.github.mykytovych.furryworld.registry.ModItems;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** The four parts of a fursuit, in the order in which settlements share their patterns. */
public enum FursuitPart {
    PAWS("paws", ArmorItem.Type.BOOTS, ReputationLevel.ACQUAINTANCE),
    LEGS("legs", ArmorItem.Type.LEGGINGS, ReputationLevel.FRIEND),
    BODY("body", ArmorItem.Type.CHESTPLATE, ReputationLevel.FRIEND),
    HEAD("head", ArmorItem.Type.HELMET, ReputationLevel.FAMILY);

    private final String name;
    private final ArmorItem.Type armorType;
    private final ReputationLevel level;

    FursuitPart(String name, ArmorItem.Type armorType, ReputationLevel level) {
        this.name = name;
        this.armorType = armorType;
        this.level = level;
    }

    public String itemName() {
        return "fursuit_" + name;
    }

    public ArmorItem.Type armorType() {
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
