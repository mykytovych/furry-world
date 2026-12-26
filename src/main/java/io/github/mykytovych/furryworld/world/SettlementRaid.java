package io.github.mykytovych.furryworld.world;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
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
    final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("raid.furry_world.title"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    SettlementRaid(BlockPos stand, int packSize, long startTime) {
        this.stand = stand;
        this.packSize = packSize;
        this.startTime = startTime;
    }

    static SettlementRaid load(CompoundTag tag) {
        SettlementRaid raid = new SettlementRaid(BlockPos.of(tag.getLong("Stand")), tag.getInt("PackSize"), tag.getLong("StartTime"));
        UUIDUtil.CODEC_SET.parse(NbtOps.INSTANCE, tag.get("Wolves")).ifSuccess(raid.wolves::addAll);
        UUIDUtil.CODEC_SET.parse(NbtOps.INSTANCE, tag.get("Defenders")).ifSuccess(raid.defenders::addAll);
        return raid;
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Stand", stand.asLong());
        tag.putInt("PackSize", packSize);
        tag.putLong("StartTime", startTime);
        tag.put("Wolves", UUIDUtil.CODEC_SET.encodeStart(NbtOps.INSTANCE, wolves).getOrThrow());
        tag.put("Defenders", UUIDUtil.CODEC_SET.encodeStart(NbtOps.INSTANCE, defenders).getOrThrow());
        return tag;
    }
}
