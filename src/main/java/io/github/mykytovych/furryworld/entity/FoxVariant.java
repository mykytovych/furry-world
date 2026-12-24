package io.github.mykytovych.furryworld.entity;

import net.minecraft.util.StringRepresentable;

/** Fur colors of the fox. The name is used in saves and in texture file names. */
public enum FoxVariant implements StringRepresentable {
    RED("red"),
    SNOW("snow"),
    SILVER("silver");

    private final String name;

    FoxVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
