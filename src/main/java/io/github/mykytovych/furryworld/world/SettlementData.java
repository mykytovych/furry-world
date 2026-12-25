package io.github.mykytovych.furryworld.world;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** What every settlement of a dimension remembers about players. Settlements are identified by the main block of their stand. */
final class SettlementData extends SavedData {
    private static final String FILE_NAME = "furry_world_settlements";

    private final Map<BlockPos, Map<UUID, PlayerRecord>> settlements = new HashMap<>();

    private SettlementData() {
    }

    static SettlementData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(SettlementData::new, SettlementData::load), FILE_NAME);
    }

    PlayerRecord getRecord(BlockPos stand, UUID player) {
        return settlements.computeIfAbsent(stand.immutable(), pos -> new HashMap<>()).computeIfAbsent(player, id -> new PlayerRecord());
    }

    private static SettlementData load(CompoundTag tag, HolderLookup.Provider registries) {
        SettlementData data = new SettlementData();
        for (Tag element : tag.getList("Players", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            PlayerRecord playerRecord = data.getRecord(BlockPos.of(entry.getLong("Stand")), entry.getUUID("Player"));
            playerRecord.reputation = entry.getInt("Reputation");
            playerRecord.day = entry.getLong("Day");
            playerRecord.completedRequests = entry.getInt("CompletedRequests");
            playerRecord.gotFood = entry.getBoolean("GotFood");
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        settlements.forEach((stand, records) -> records.forEach((player, playerRecord) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            entry.putUUID("Player", player);
            entry.putInt("Reputation", playerRecord.reputation);
            entry.putLong("Day", playerRecord.day);
            entry.putInt("CompletedRequests", playerRecord.completedRequests);
            entry.putBoolean("GotFood", playerRecord.gotFood);
            players.add(entry);
        }));
        tag.put("Players", players);
        return tag;
    }

    static final class PlayerRecord {
        int reputation;
        /** The game day the fields below belong to. */
        long day = -1;
        /** One bit for each request of the day. */
        int completedRequests;
        boolean gotFood;
    }
}
