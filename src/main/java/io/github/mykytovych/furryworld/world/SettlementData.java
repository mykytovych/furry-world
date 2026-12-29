package io.github.mykytovych.furryworld.world;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** What every settlement of a dimension remembers about players, residents and raids. Settlements are identified by the main block of their stand. */
final class SettlementData extends SavedData {
    private static final String FILE_NAME = "furry_world_settlements";

    private final Map<BlockPos, Map<UUID, PlayerRecord>> settlements = new HashMap<>();
    /** Living residents of each settlement. An empty set means that all of them are gone, a missing one that nobody has checked yet. */
    final Map<BlockPos, Set<UUID>> residents = new HashMap<>();
    /** Raids that are going on, by the stand of the settlement. */
    final Map<BlockPos, SettlementRaid> raids = new HashMap<>();
    /** The game day of the last night raid of each settlement. */
    final Map<BlockPos, Long> raidDays = new HashMap<>();
    /** The game time from which the next cub may be born in each settlement. */
    final Map<BlockPos, Long> birthTimes = new HashMap<>();
    /** Recently measured settlements. They are not saved. */
    final Map<BlockPos, SettlementSize> sizes = new HashMap<>();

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
            SettlementGift.CODEC.listOf().parse(NbtOps.INSTANCE, entry.get("Gifts")).result().ifPresent(playerRecord.gifts::addAll);
        }
        for (Tag element : tag.getList("Residents", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            Set<UUID> ids = new HashSet<>();
            entry.getList("Ids", Tag.TAG_INT_ARRAY).forEach(id -> ids.add(NbtUtils.loadUUID(id)));
            data.residents.put(BlockPos.of(entry.getLong("Stand")), ids);
        }
        for (Tag element : tag.getList("Raids", Tag.TAG_COMPOUND)) {
            SettlementRaid raid = SettlementRaid.load((CompoundTag) element);
            data.raids.put(raid.stand, raid);
        }
        for (Tag element : tag.getList("RaidDays", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            data.raidDays.put(BlockPos.of(entry.getLong("Stand")), entry.getLong("Day"));
        }
        for (Tag element : tag.getList("Births", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            data.birthTimes.put(BlockPos.of(entry.getLong("Stand")), entry.getLong("Time"));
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
            entry.put("Gifts", SettlementGift.CODEC.listOf().encodeStart(NbtOps.INSTANCE, List.copyOf(playerRecord.gifts)).getOrThrow());
            players.add(entry);
        }));
        tag.put("Players", players);

        ListTag settledResidents = new ListTag();
        residents.forEach((stand, ids) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            ListTag idTags = new ListTag();
            ids.forEach(id -> idTags.add(NbtUtils.createUUID(id)));
            entry.put("Ids", idTags);
            settledResidents.add(entry);
        });
        tag.put("Residents", settledResidents);

        ListTag activeRaids = new ListTag();
        raids.values().forEach(raid -> activeRaids.add(raid.save()));
        tag.put("Raids", activeRaids);

        ListTag days = new ListTag();
        raidDays.forEach((stand, day) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            entry.putLong("Day", day);
            days.add(entry);
        });
        tag.put("RaidDays", days);

        ListTag births = new ListTag();
        birthTimes.forEach((stand, time) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            entry.putLong("Time", time);
            births.add(entry);
        });
        tag.put("Births", births);
        return tag;
    }

    static final class PlayerRecord {
        int reputation;
        /** The game day the fields below belong to. */
        long day = -1;
        /** One bit for each request of the day. */
        int completedRequests;
        final Set<SettlementGift> gifts = EnumSet.noneOf(SettlementGift.class);
    }
}
