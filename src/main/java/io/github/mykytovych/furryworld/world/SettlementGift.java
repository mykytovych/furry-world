package io.github.mykytovych.furryworld.world;

import com.mojang.serialization.Codec;
import io.github.mykytovych.furryworld.advancement.Deed;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** What the residents of a settlement share with players. Everybody gets each kind once per game day. */
public enum SettlementGift implements StringRepresentable {
    FOOD(Deed.RECEIVE_FOOD),
    ORE(Deed.RECEIVE_ORE),
    WOOD(Deed.RECEIVE_WOOD);

    public static final Codec<SettlementGift> CODEC = StringRepresentable.fromEnum(SettlementGift::values);

    private final Deed deed;

    SettlementGift(Deed deed) {
        this.deed = deed;
    }

    /** What a player who gets this gift does for his advancements. */
    public Deed deed() {
        return deed;
    }

    /** The name is used in saves and translation keys. */
    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
