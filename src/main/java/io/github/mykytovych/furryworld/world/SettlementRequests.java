package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.network.StandPayload;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import io.github.mykytovych.furryworld.world.SettlementData.PlayerRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** The daily requests on a settlement stand. All players have their own ones, and they change each game day. */
public final class SettlementRequests {
    private static final double MAX_DISTANCE = 8.0;

    private SettlementRequests() {
    }

    /** Shows the stand to the player. */
    public static void openStand(ServerPlayer player, BlockPos stand) {
        sendStand(player, stand, true);
    }

    /** Takes the requested items from the player, if there are enough, and adds reputation. */
    public static void complete(ServerPlayer player, BlockPos stand, long day, int index) {
        ServerLevel level = player.serverLevel();
        if (!stand.closerToCenterThan(player.position(), MAX_DISTANCE)
                || !level.getPoiManager().existsAtPosition(ModPoiTypes.SETTLEMENT_STAND.getKey(), stand)) {
            return;
        }
        List<StandPayload.Request> requests = findRequests(level, stand, player.getUUID());
        if (day == Settlements.today(level) && index >= 0 && index < requests.size()) {
            StandPayload.Request request = requests.get(index);
            if (!request.completed() && player.getInventory().countItem(request.item().value()) >= request.count()) {
                player.getInventory().clearOrCountMatchingItems(stack -> stack.is(request.item()), request.count(),
                        player.inventoryMenu.getCraftSlots());
                Settlements.getRecordOfToday(level, stand, player.getUUID()).completedRequests |= 1 << index;
                Settlements.changeReputation(player, stand, ServerConfig.REPUTATION_REQUEST.get());
                level.playSound(null, stand, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.0F);
            }
        }
        sendStand(player, stand, false);
    }

    private static void sendStand(ServerPlayer player, BlockPos stand, boolean open) {
        ServerLevel level = player.serverLevel();
        PacketDistributor.sendToPlayer(player, new StandPayload(stand, open, Settlements.today(level),
                Settlements.getReputation(level, stand, player.getUUID()), Settlements.isInhabited(level, stand), findRequests(level, stand, player.getUUID())));
    }

    /** The requests follow from the settlement, the player and the day, so only the completed ones have to be saved. */
    private static List<StandPayload.Request> findRequests(ServerLevel level, BlockPos stand, UUID player) {
        if (!Settlements.isInhabited(level, stand)) {
            return List.of();
        }
        PlayerRecord playerRecord = Settlements.getRecordOfToday(level, stand, player);
        List<Holder.Reference<SettlementRequest>> candidates = new ArrayList<>(
                level.registryAccess().registryOrThrow(SettlementRequest.REGISTRY_KEY).holders().toList());
        candidates.sort(Comparator.comparing(candidate -> candidate.key().location()));
        RandomSource random = RandomSource.create(
                Mth.murmurHash3Mixer(stand.hashCode()) * 31L + player.hashCode() * 17L + playerRecord.day * 341873128712L);
        Util.shuffle(candidates, random);

        List<StandPayload.Request> requests = new ArrayList<>();
        for (Holder.Reference<SettlementRequest> candidate : candidates.subList(0, Math.min(candidates.size(), ServerConfig.REQUESTS_PER_DAY.get()))) {
            SettlementRequest request = candidate.value();
            int count = Mth.nextInt(random, request.minCount(), request.maxCount());
            boolean completed = (playerRecord.completedRequests & 1 << requests.size()) != 0;
            requests.add(new StandPayload.Request(request.item().builtInRegistryHolder(), count, request.asker().getDescription(), completed));
        }
        return requests;
    }
}
