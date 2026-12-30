package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.item.FursuitPart;
import io.github.mykytovych.furryworld.network.StandPayload;
import io.github.mykytovych.furryworld.registry.ModPoiTypes;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.SettlementData.PlayerRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

/** The daily requests on a settlement stand. All players have their own ones, and they change each game day. */
public final class SettlementRequests {
    private static final double MAX_DISTANCE = 8.0;

    private SettlementRequests() {
    }

    /** Shows the stand to the player. */
    public static void openStand(ServerPlayer player, BlockPos stand) {
        // The player may have earned the reputation before there were advancements for it.
        ModTriggers.REPUTATION.get().trigger(player, ReputationLevel.of(Settlements.getReputation(player.serverLevel(), stand, player.getUUID())));
        sendStand(player, stand, true);
    }

    /** Takes the requested items from the player, if there are enough, and adds reputation. */
    public static void complete(ServerPlayer player, BlockPos stand, long day, int index) {
        ServerLevel level = player.serverLevel();
        if (!canUse(player, stand)) {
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
                ModTriggers.DEED.get().trigger(player, Deed.COMPLETE_REQUEST);
                level.playSound(null, stand, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.0F);
            }
        }
        sendStand(player, stand, false);
    }

    /** Gives the player a fursuit pattern, if the settlement trusts them enough and they do not carry one already. */
    public static void takePattern(ServerPlayer player, BlockPos stand, FursuitPart part) {
        ServerLevel level = player.serverLevel();
        if (!canUse(player, stand)) {
            return;
        }
        ItemStack pattern = new ItemStack(part.pattern());
        if (Settlements.isInhabited(level, stand) && !player.getInventory().contains(pattern)
                && ReputationLevel.of(Settlements.getReputation(level, stand, player.getUUID())).compareTo(part.level()) >= 0) {
            ItemHandlerHelper.giveItemToPlayer(player, pattern);
        }
        sendStand(player, stand, false);
    }

    /** Takes all stolen sacks in the stack and adds reputation for each. It does not matter which settlement they come from. */
    public static void returnStolen(ServerPlayer player, BlockPos stand, ItemStack sacks) {
        ServerLevel level = player.serverLevel();
        if (!Settlements.isInhabited(level, stand)) {
            player.displayClientMessage(Component.translatable("gui.furry_world.stand.abandoned"), true);
            return;
        }
        int count = sacks.getCount();
        sacks.shrink(count);
        Settlements.changeReputation(player, stand, count * ServerConfig.REPUTATION_STOLEN_SACK.get());
        ModTriggers.DEED.get().trigger(player, Deed.RETURN_SACK);
        level.playSound(null, stand, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.0F);
    }

    private static boolean canUse(ServerPlayer player, BlockPos stand) {
        return stand.closerToCenterThan(player.position(), MAX_DISTANCE)
                && player.serverLevel().getPoiManager().existsAtPosition(ModPoiTypes.SETTLEMENT_STAND.getKey(), stand);
    }

    private static void sendStand(ServerPlayer player, BlockPos stand, boolean open) {
        ServerLevel level = player.serverLevel();
        StandPayload.Population population = new StandPayload.Population(Settlements.isInhabited(level, stand),
                Settlements.countResidents(level, stand), Settlements.measureNow(level, stand).beds().size());
        PacketDistributor.sendToPlayer(player, new StandPayload(stand, open, Settlements.today(level),
                Settlements.getReputation(level, stand, player.getUUID()), population, findRequests(level, stand, player.getUUID())));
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
