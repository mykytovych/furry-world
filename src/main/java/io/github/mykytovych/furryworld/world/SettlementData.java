package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.FurryWorld;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** What every settlement of a dimension remembers about players, residents and raids. Settlements are identified by the main block of their stand. */
final class SettlementData extends SavedData {
    private static final SavedDataType<SettlementData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "settlements"), SettlementData::new,
            CompoundTag.CODEC.xmap(SettlementData::load, SettlementData::save));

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
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    PlayerRecord getRecord(BlockPos stand, UUID player) {
        return settlements.computeIfAbsent(stand.immutable(), pos -> new HashMap<>()).computeIfAbsent(player, id -> new PlayerRecord());
    }

    private static SettlementData load(CompoundTag tag) {
        SettlementData data = new SettlementData();
        for (Tag element : tag.getListOrEmpty("Players")) {
            CompoundTag entry = (CompoundTag) element;
            PlayerRecord playerRecord = data.getRecord(BlockPos.of(entry.getLongOr("Stand", 0L)), entry.read("Player", UUIDUtil.CODEC).orElseThrow());
            playerRecord.reputation = entry.getIntOr("Reputation", 0);
            playerRecord.day = entry.getLongOr("Day", 0L);
            playerRecord.completedRequests = entry.getIntOr("CompletedRequests", 0);
            entry.read("Gifts", SettlementGift.CODEC.listOf()).ifPresent(playerRecord.gifts::addAll);
        }
        for (Tag element : tag.getListOrEmpty("Residents")) {
            CompoundTag entry = (CompoundTag) element;
            Set<UUID> ids = new HashSet<>();
            entry.read("Ids", UUIDUtil.CODEC_SET).ifPresent(ids::addAll);
            data.residents.put(BlockPos.of(entry.getLongOr("Stand", 0L)), ids);
        }
        for (Tag element : tag.getListOrEmpty("Raids")) {
            SettlementRaid raid = SettlementRaid.load((CompoundTag) element);
            data.raids.put(raid.stand, raid);
        }
        for (Tag element : tag.getListOrEmpty("RaidDays")) {
            CompoundTag entry = (CompoundTag) element;
            data.raidDays.put(BlockPos.of(entry.getLongOr("Stand", 0L)), entry.getLongOr("Day", 0L));
        }
        for (Tag element : tag.getListOrEmpty("Births")) {
            CompoundTag entry = (CompoundTag) element;
            data.birthTimes.put(BlockPos.of(entry.getLongOr("Stand", 0L)), entry.getLongOr("Time", 0L));
        }
        return data;
    }

    private CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag players = new ListTag();
        settlements.forEach((stand, records) -> records.forEach((player, playerRecord) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            entry.store("Player", UUIDUtil.CODEC, player);
            entry.putInt("Reputation", playerRecord.reputation);
            entry.putLong("Day", playerRecord.day);
            entry.putInt("CompletedRequests", playerRecord.completedRequests);
            entry.store("Gifts", SettlementGift.CODEC.listOf(), List.copyOf(playerRecord.gifts));
            players.add(entry);
        }));
        tag.put("Players", players);

        ListTag settledResidents = new ListTag();
        residents.forEach((stand, ids) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Stand", stand.asLong());
            entry.store("Ids", UUIDUtil.CODEC_SET, ids);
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
