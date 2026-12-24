package io.github.mykytovych.furryworld.entity;

import net.minecraft.util.StringRepresentable;

/** Fur colors of the herder dog. The name is used in saves and in texture file names. */
public enum DogVariant implements StringRepresentable {
    MINT("mint"),
    PINE("pine"),
    OLIVE("olive");

    private final String name;

    DogVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
