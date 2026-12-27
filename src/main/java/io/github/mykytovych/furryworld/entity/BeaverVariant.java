package io.github.mykytovych.furryworld.entity;

import net.minecraft.util.StringRepresentable;

/** Fur colors of the lumberjack beaver. The name is used in saves and in texture file names. */
public enum BeaverVariant implements StringRepresentable {
    CHESTNUT("chestnut"),
    DARK("dark"),
    GOLDEN("golden");

    private final String name;

    BeaverVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
