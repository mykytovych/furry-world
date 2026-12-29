package io.github.mykytovych.furryworld.entity;

import net.minecraft.util.StringRepresentable;

/** Fur colors of the miner mole. The name is used in saves and in texture file names. */
public enum MoleVariant implements StringRepresentable {
    CHARCOAL("charcoal"),
    BROWN("brown"),
    CREAM("cream");

    private final String name;

    MoleVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
