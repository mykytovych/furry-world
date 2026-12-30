package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.item.FursuitItem;
import io.github.mykytovych.furryworld.item.SadTools;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import io.github.mykytovych.furryworld.world.SettlementRaids;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

/** What a resident says to players who talk to him. He speaks only when he is spoken to. */
class SmallTalk {
    private static final String KEY = "message.furry_world.talk.";
    /** How often he notices the weather, the time or the clothes of the player instead of talking about himself. */
    private static final float REMARK_CHANCE = 0.5F;

    private final ResidentEntity<?> resident;
    /** The hint each player heard last. He gives it once a day, because after that it is known. */
    private final Map<UUID, Hint> hints = new HashMap<>();
    private String lastLine = "";

    SmallTalk(ResidentEntity<?> resident) {
        this.resident = resident;
    }

    /** Something useful, and just a line when the player has already heard it today. In a raid there is no time for hints. */
    Component hint(ServerPlayer player, String key, Object... arguments) {
        Hint hint = new Hint(key, Settlements.today(resident.level()));
        if (isRaided() || hint.equals(hints.put(player.getUUID(), hint))) {
            return line(player);
        }
        return Component.translatable(key, arguments);
    }

    /** A line that fits the moment, never the same one twice in a row. */
    Component line(ServerPlayer player) {
        Topic topic = chooseTopic(player);
        String speaker = topic.personal ? BuiltInRegistries.ENTITY_TYPE.getKey(resident.getType()).getPath() + "." : "";
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= topic.lines; i++) {
            lines.add(KEY + speaker + topic.name().toLowerCase(Locale.ROOT) + "." + i);
        }
        lines.remove(lastLine);
        lastLine = Util.getRandom(lines, resident.getRandom());
        return Component.translatable("message.furry_world.talk", Component.translatable(lastLine));
    }

    private Topic chooseTopic(ServerPlayer player) {
        ReputationLevel level = getReputationLevel(player);
        if (isRaided()) {
            return Topic.RAID;
        }
        if (level == ReputationLevel.ENEMY) {
            return Topic.ENEMY;
        }
        RandomSource random = resident.getRandom();
        List<Topic> remarks = findRemarks(player);
        if (!remarks.isEmpty() && random.nextFloat() < REMARK_CHANCE) {
            return Util.getRandom(remarks, random);
        }
        if (resident.isBaby()) {
            return Topic.CUB;
        }
        return switch (level) {
            case ENEMY, STRANGER -> Topic.STRANGER;
            case ACQUAINTANCE -> Topic.ACQUAINTANCE;
            case FRIEND, FAMILY -> Topic.FRIEND;
        };
    }

    private List<Topic> findRemarks(ServerPlayer player) {
        List<Topic> remarks = new ArrayList<>();
        // Guardians do not sleep.
        if (resident.level().isDarkOutside() && resident.isTimid()) {
            remarks.add(Topic.NIGHT);
        }
        if (resident.level().isRainingAt(resident.blockPosition())) {
            remarks.add(Topic.RAIN);
        }
        if (FursuitItem.isWearingFullSuit(player)) {
            remarks.add(Topic.FURSUIT);
        }
        if (SadTools.isCryingPickaxe(player.getMainHandItem())) {
            remarks.add(Topic.CRYING_PICKAXE);
        }
        return remarks;
    }

    private boolean isRaided() {
        BlockPos home = resident.getHome();
        return home != null && !resident.isAwayFromHome() && SettlementRaids.isActive((ServerLevel) resident.level(), home);
    }

    /** Without a settlement he knows nobody. */
    private ReputationLevel getReputationLevel(ServerPlayer player) {
        BlockPos home = resident.getHome();
        return home == null ? ReputationLevel.STRANGER
                : ReputationLevel.of(Settlements.getReputation((ServerLevel) resident.level(), home, player.getUUID()));
    }

    private record Hint(String key, long day) {
    }

    /** The lines are in the language files, numbered from 1. */
    private enum Topic {
        STRANGER(3, true),
        ACQUAINTANCE(3, true),
        FRIEND(3, true),
        CUB(4, false),
        ENEMY(3, false),
        RAID(2, false),
        NIGHT(2, false),
        RAIN(2, false),
        FURSUIT(2, false),
        CRYING_PICKAXE(2, false);

        private final int lines;
        /** Whether each kind of residents has lines of its own. */
        private final boolean personal;

        Topic(int lines, boolean personal) {
            this.lines = lines;
            this.personal = personal;
        }
    }
}
