package io.github.mykytovych.furryworld.entity;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/** Fur colors of the fox. The name is used in saves and in texture file names. */
public enum FoxVariant implements StringRepresentable {
    RED("red"),
    SNOW("snow"),
    SILVER("silver");

    public static final Codec<FoxVariant> CODEC = StringRepresentable.fromEnum(FoxVariant::values);
    private static final IntFunction<FoxVariant> BY_ID =
            ByIdMap.continuous(FoxVariant::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    private final String name;

    FoxVariant(String name) {
        this.name = name;
    }

    public static FoxVariant byId(int id) {
        return BY_ID.apply(id);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
