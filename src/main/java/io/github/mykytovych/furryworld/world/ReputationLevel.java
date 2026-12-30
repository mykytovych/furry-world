package io.github.mykytovych.furryworld.world;

import com.mojang.serialization.Codec;
import io.github.mykytovych.furryworld.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

/** How a settlement treats a player, from the worst to the best. */
public enum ReputationLevel implements StringRepresentable {
    ENEMY("enemy", ChatFormatting.RED),
    STRANGER("stranger", ChatFormatting.GRAY),
    ACQUAINTANCE("acquaintance", ChatFormatting.YELLOW),
    FRIEND("friend", ChatFormatting.GREEN),
    FAMILY("family", ChatFormatting.AQUA);

    public static final Codec<ReputationLevel> CODEC = StringRepresentable.fromEnum(ReputationLevel::values);

    private final String name;
    private final ChatFormatting color;

    ReputationLevel(String name, ChatFormatting color) {
        this.name = name;
        this.color = color;
    }

    public static ReputationLevel of(int points) {
        ReputationLevel result = ENEMY;
        for (ReputationLevel level : values()) {
            if (level != ENEMY && points >= level.minPoints()) {
                result = level;
            }
        }
        return result;
    }

    /** The lowest number of points of this level. Everything below zero is an enemy. */
    public int minPoints() {
        return switch (this) {
            case ENEMY -> Integer.MIN_VALUE;
            case STRANGER -> 0;
            case ACQUAINTANCE -> ServerConfig.REPUTATION_ACQUAINTANCE.get();
            case FRIEND -> ServerConfig.REPUTATION_FRIEND.get();
            case FAMILY -> ServerConfig.REPUTATION_FAMILY.get();
        };
    }

    /** The name is used in advancement files and translation keys. */
    @Override
    public String getSerializedName() {
        return name;
    }

    public ChatFormatting color() {
        return color;
    }

    public MutableComponent displayName() {
        return Component.translatable("reputation.furry_world." + name);
    }

    /** What the settlement does for a player of this level. */
    public MutableComponent description() {
        return Component.translatable("reputation.furry_world." + name + ".description");
    }
}
