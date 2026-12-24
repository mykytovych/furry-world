package io.github.mykytovych.furryworld.entity;

import net.minecraft.util.StringRepresentable;

/** Fur colors of the guardian bear. The name is used in saves and in texture file names. */
public enum BearVariant implements StringRepresentable {
    BROWN("brown"),
    BLACK("black"),
    POLAR("polar");

    private final String name;

    BearVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
