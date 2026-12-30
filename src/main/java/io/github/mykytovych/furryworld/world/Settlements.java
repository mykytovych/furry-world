package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.SettlementData.PlayerRecord;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Finds settlements by their stands and keeps the reputation of players in them. */
public final class Settlements {
    /** Measuring a settlement takes some time, and houses do not change every moment. */
    private static final int SIZE_LIFETIME = 100;
    private static final int TICKS_PER_SECOND = 20;

    private Settlements() {
    }

    /** Returns the closest settlement stand within the radius. The game indexes stands, so the search is cheap. */
    public static Optional<BlockPos> findNearest(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(type -> type.is(ModPoiTypes.SETTLEMENT_STAND.key()), pos, radius,
                PoiManager.Occupancy.ANY);
    }

    /** Returns the stand of the settlement this place belongs to. */
    public static Optional<BlockPos> findContaining(ServerLevel level, BlockPos pos) {
        int maxRadius = Math.max(ServerConfig.SETTLEMENT_RADIUS.get(), ServerConfig.SETTLEMENT_MAX_RADIUS.get());
        return level.getPoiManager().findAll(type -> type.is(ModPoiTypes.SETTLEMENT_STAND.key()), stand -> true, pos, maxRadius, PoiManager.Occupancy.ANY)
                .filter(stand -> stand.distSqr(pos) <= Mth.square((double) getSize(level, stand).radius()))
                .min(Comparator.comparingDouble(pos::distSqr));
    }

    public static SettlementSize getSize(ServerLevel level, BlockPos stand) {
        SettlementData data = SettlementData.get(level);
        SettlementSize size = data.sizes.get(stand);
        if (size == null || level.getGameTime() - size.time() >= SIZE_LIFETIME) {
            size = measureNow(level, stand);
        }
        return size;
    }

    static SettlementSize measureNow(ServerLevel level, BlockPos stand) {
        SettlementSize size = SettlementSize.measure(level, stand);
        SettlementData.get(level).sizes.put(stand.immutable(), size);
        return size;
    }

    public static int countResidents(ServerLevel level, BlockPos stand) {
        return SettlementData.get(level).residents.getOrDefault(stand, Set.of()).size();
    }

    /** Whether a new resident would have a bed. */
    public static boolean hasRoom(ServerLevel level, BlockPos stand) {
        int residents = countResidents(level, stand);
        return residents < ServerConfig.SETTLEMENT_MAX_RESIDENTS.get() && residents < getSize(level, stand).beds().size();
    }

    /** Whether it is time for a cub. There is always a pause between two of them, also before the first one. */
    public static boolean isReadyForCub(ServerLevel level, BlockPos stand) {
        if (!hasRoom(level, stand) || SettlementRaids.isActive(level, stand)) {
            return false;
        }
        Long time = SettlementData.get(level).birthTimes.get(stand);
        if (time == null) {
            postponeBirths(level, stand);
            return false;
        }
        return level.getGameTime() >= time;
    }

    public static void postponeBirths(ServerLevel level, BlockPos stand) {
        SettlementData data = SettlementData.get(level);
        data.birthTimes.put(stand.immutable(), level.getGameTime() + (long) ServerConfig.BIRTH_INTERVAL.get() * TICKS_PER_SECOND);
        data.setDirty();
    }

    /** Shows a message above the hotbar to everybody in the settlement. */
    public static void announce(ServerLevel level, BlockPos stand, Component message) {
        getPlayersInside(level, stand).forEach(player -> player.sendOverlayMessage(message));
    }

    public static List<ServerPlayer> getPlayersInside(ServerLevel level, BlockPos stand) {
        int radius = getSize(level, stand).radius();
        return level.getPlayers(player -> stand.closerToCenterThan(player.position(), radius));
    }

    public static void addResident(ServerLevel level, BlockPos stand, UUID resident) {
        SettlementData data = SettlementData.get(level);
        if (data.residents.computeIfAbsent(stand.immutable(), pos -> new HashSet<>()).add(resident)) {
            data.setDirty();
        }
    }

    /** Called when a resident dies or disappears for good. */
    public static void removeResident(ServerLevel level, BlockPos stand, UUID resident) {
        SettlementData data = SettlementData.get(level);
        Set<UUID> residents = data.residents.get(stand);
        if (residents != null && residents.remove(resident)) {
            data.setDirty();
        }
    }

    /** Whether somebody still lives there. In an empty settlement nobody can change his mind about a player. */
    public static boolean isInhabited(ServerLevel level, BlockPos stand) {
        SettlementData data = SettlementData.get(level);
        Set<UUID> residents = data.residents.get(stand);
        if (residents != null) {
            return !residents.isEmpty();
        }
        // Nobody has signed up here yet: the residents are not loaded, just appeared or were gone before the mod kept this list.
        int radius = getSize(level, stand).radius();
        boolean loaded = ChunkPos.rangeClosed(ChunkPos.containing(stand), (radius >> 4) + 1).allMatch(chunk -> level.areEntitiesLoaded(chunk.pack()));
        if (!loaded || !level.getEntitiesOfClass(ResidentEntity.class, new AABB(stand).inflate(radius),
                resident -> resident.getHome() == null || resident.getHome().equals(stand)).isEmpty()) {
            return true;
        }
        data.residents.put(stand.immutable(), new HashSet<>());
        data.setDirty();
        return false;
    }

    public static int getReputation(ServerLevel level, BlockPos stand, UUID player) {
        return getRecordOfToday(level, stand, player).reputation;
    }

    public static void changeReputation(ServerPlayer player, BlockPos stand, int change) {
        changeReputation(player.level(), player.getUUID(), stand, change);
    }

    /** Changes the reputation, unless nobody is left in the settlement to notice. */
    static void changeReputation(ServerLevel level, UUID playerId, BlockPos stand, int change) {
        if (change != 0 && isInhabited(level, stand)) {
            applyChange(level, playerId, stand, change);
        }
    }

    /** Sets the reputation even in an empty settlement. */
    public static void setReputation(ServerPlayer player, BlockPos stand, int points) {
        applyChange(player.level(), player.getUUID(), stand, points - getReputation(player.level(), stand, player.getUUID()));
    }

    /** Tells the player about the change above the hotbar, if they are online. */
    private static void applyChange(ServerLevel level, UUID playerId, BlockPos stand, int change) {
        if (change == 0) {
            return;
        }
        PlayerRecord playerRecord = getRecordOfToday(level, stand, playerId);
        ReputationLevel oldLevel = ReputationLevel.of(playerRecord.reputation);
        playerRecord.reputation += change;
        SettlementData.get(level).setDirty();

        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
        if (player == null) {
            return;
        }
        ReputationLevel newLevel = ReputationLevel.of(playerRecord.reputation);
        ModTriggers.REPUTATION.get().trigger(player, newLevel);
        String key = newLevel == oldLevel ? "message.furry_world.reputation" : "message.furry_world.reputation.new_level";
        player.sendOverlayMessage(Component.translatable(key, String.format("%+d", change), playerRecord.reputation,
                newLevel.displayName().withStyle(newLevel.color())).withStyle(change > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    /** Remembers that the player got this gift today. Returns false if they already had one of this kind. */
    public static boolean takeDailyGift(ServerLevel level, BlockPos stand, UUID player, SettlementGift gift) {
        if (!getRecordOfToday(level, stand, player).gifts.add(gift)) {
            return false;
        }
        SettlementData.get(level).setDirty();
        return true;
    }

    public static long today(Level level) {
        return level.getDefaultClockTime() / SharedConstants.TICKS_PER_GAME_DAY;
    }

    /** Starts a new day in the record if needed: daily things reset and a bad reputation gets a little better. */
    static PlayerRecord getRecordOfToday(ServerLevel level, BlockPos stand, UUID player) {
        SettlementData data = SettlementData.get(level);
        PlayerRecord playerRecord = data.getRecord(stand, player);
        long today = today(level);
        if (playerRecord.day != today) {
            if (playerRecord.reputation < 0 && today > playerRecord.day && isInhabited(level, stand)) {
                long recovered = playerRecord.reputation + (today - playerRecord.day) * ServerConfig.REPUTATION_DAILY_RECOVERY.get();
                playerRecord.reputation = (int) Math.min(0, recovered);
            }
            playerRecord.day = today;
            playerRecord.completedRequests = 0;
            playerRecord.gifts.clear();
            data.setDirty();
        }
        return playerRecord;
    }
}
