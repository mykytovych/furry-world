package io.github.mykytovych.furryworld.world;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;

/** A pack of barbarians that attacks one settlement. */
final class SettlementRaid {
    final BlockPos stand;
    final int packSize;
    /** The barbarians that are still alive. */
    final Set<UUID> wolves = new HashSet<>();
    /** Players who fought in this raid. */
    final Set<UUID> defenders = new HashSet<>();
    final long startTime;
    final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("raid.furry_world.title"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    SettlementRaid(BlockPos stand, int packSize, long startTime) {
        this.stand = stand;
        this.packSize = packSize;
        this.startTime = startTime;
    }

    static SettlementRaid load(CompoundTag tag) {
        SettlementRaid raid = new SettlementRaid(BlockPos.of(tag.getLongOr("Stand", 0L)), tag.getIntOr("PackSize", 1), tag.getLongOr("StartTime", 0L));
        tag.read("Wolves", UUIDUtil.CODEC_SET).ifPresent(raid.wolves::addAll);
        tag.read("Defenders", UUIDUtil.CODEC_SET).ifPresent(raid.defenders::addAll);
        return raid;
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Stand", stand.asLong());
        tag.putInt("PackSize", packSize);
        tag.putLong("StartTime", startTime);
        tag.store("Wolves", UUIDUtil.CODEC_SET, wolves);
        tag.store("Defenders", UUIDUtil.CODEC_SET, defenders);
        return tag;
    }
}
