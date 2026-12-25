package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import io.github.mykytovych.furryworld.world.SettlementData.PlayerRecord;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.Level;

/** Finds settlements by their stands and keeps the reputation of players in them. */
public final class Settlements {
    private Settlements() {
    }

    /** Returns the closest settlement stand within the radius. The game indexes stands, so the search is cheap. */
    public static Optional<BlockPos> findNearest(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(type -> type.is(ModPoiTypes.SETTLEMENT_STAND.getKey()), pos, radius,
                PoiManager.Occupancy.ANY);
    }

    public static int getReputation(ServerLevel level, BlockPos stand, UUID player) {
        return getRecordOfToday(level, stand, player).reputation;
    }

    /** Changes the reputation and tells the player about it above the hotbar. */
    public static void changeReputation(ServerPlayer player, BlockPos stand, int change) {
        if (change == 0) {
            return;
        }
        PlayerRecord playerRecord = getRecordOfToday(player.serverLevel(), stand, player.getUUID());
        ReputationLevel oldLevel = ReputationLevel.of(playerRecord.reputation);
        playerRecord.reputation += change;
        SettlementData.get(player.serverLevel()).setDirty();

        ReputationLevel newLevel = ReputationLevel.of(playerRecord.reputation);
        String key = newLevel == oldLevel ? "message.furry_world.reputation" : "message.furry_world.reputation.new_level";
        player.displayClientMessage(Component.translatable(key, String.format("%+d", change), playerRecord.reputation,
                newLevel.displayName().withStyle(newLevel.color())).withStyle(change > 0 ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /** Remembers that the player got food today. Returns false if they already had some. */
    public static boolean takeDailyFood(ServerLevel level, BlockPos stand, UUID player) {
        PlayerRecord playerRecord = getRecordOfToday(level, stand, player);
        if (playerRecord.gotFood) {
            return false;
        }
        playerRecord.gotFood = true;
        SettlementData.get(level).setDirty();
        return true;
    }

    static long today(Level level) {
        return level.getDayTime() / Level.TICKS_PER_DAY;
    }

    /** Starts a new day in the record if needed: daily things reset and a bad reputation gets a little better. */
    static PlayerRecord getRecordOfToday(ServerLevel level, BlockPos stand, UUID player) {
        SettlementData data = SettlementData.get(level);
        PlayerRecord playerRecord = data.getRecord(stand, player);
        long today = today(level);
        if (playerRecord.day != today) {
            if (playerRecord.reputation < 0 && today > playerRecord.day) {
                long recovered = playerRecord.reputation + (today - playerRecord.day) * ServerConfig.REPUTATION_DAILY_RECOVERY.get();
                playerRecord.reputation = (int) Math.min(0, recovered);
            }
            playerRecord.day = today;
            playerRecord.completedRequests = 0;
            playerRecord.gotFood = false;
            data.setDirty();
        }
        return playerRecord;
    }
}
