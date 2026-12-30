package io.github.mykytovych.furryworld.advancement;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Things that players do with settlements, their residents, their enemies and the blocks of the mod, and that vanilla advancement triggers do not notice. */
public enum Deed implements StringRepresentable {
    COMPLETE_REQUEST,
    RECEIVE_FOOD,
    RECEIVE_ORE,
    RECEIVE_WOOD,
    WELCOME_CUB,
    TAKE_COMPANION,
    RETURN_SACK,
    REPEL_RAID,
    MAKE_TOOL_CRY,
    MEET_CALM_WOLF,
    DISENCHANT,
    DISENCHANT_IN_FORGE,
    DISENCHANT_AT_TOP_PRICE,
    BREAK_DISENCHANTVIL;

    public static final Codec<Deed> CODEC = StringRepresentable.fromEnum(Deed::values);

    /** The name is used in advancement files. */
    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
