package io.github.mykytovych.furryworld.world;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** What the residents of a settlement share with players. Everybody gets each kind once per game day. */
public enum SettlementGift implements StringRepresentable {
    FOOD,
    ORE,
    WOOD;

    public static final Codec<SettlementGift> CODEC = StringRepresentable.fromEnum(SettlementGift::values);

    /** The name is used in saves and translation keys. */
    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
