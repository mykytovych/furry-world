package io.github.mykytovych.furryworld.entity;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/** Fur colors of the barbarian wolf. The name is used in saves and in texture file names. */
public enum WolfVariant implements StringRepresentable {
    GRAY("gray"),
    BLACK("black"),
    BROWN("brown");

    public static final Codec<WolfVariant> CODEC = StringRepresentable.fromEnum(WolfVariant::values);
    private static final IntFunction<WolfVariant> BY_ID =
            ByIdMap.continuous(WolfVariant::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    private final String name;

    WolfVariant(String name) {
        this.name = name;
    }

    public static WolfVariant byId(int id) {
        return BY_ID.apply(id);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
