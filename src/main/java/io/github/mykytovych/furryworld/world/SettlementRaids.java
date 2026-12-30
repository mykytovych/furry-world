package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.entity.BearEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.registry.ModEntities;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/** Barbarians sometimes raid a settlement at night while a player is there. The raid is repelled when the whole pack is dead. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class SettlementRaids {
    private static final int TICKS_PER_SECOND = 20;
    private static final int EARLIEST_START = 13000;
    private static final int LATEST_START = 18000;
    /** Nobody starts a raid shortly before the morning. */
    private static final int NIGHT_END = 22000;
    private static final int SPAWN_ATTEMPTS = 32;
    private static final int MAX_HEIGHT_DIFFERENCE = 16;
    private static final int PACK_SPREAD = 4;
    /** Players within this distance to the stand see the boss bar. */
    private static final int BOSS_BAR_RADIUS = 96;
    /** After this time the barbarians glow, so that nobody has to look for the last one in the dark. */
    private static final int GLOW_DELAY = 60 * TICKS_PER_SECOND;

    private SettlementRaids() {
    }

    public static boolean isActive(ServerLevel level, BlockPos stand) {
        return SettlementData.get(level).raids.containsKey(stand);
    }

    /** Sends a pack to the settlement. Returns false if there is a raid already or the pack has no place to appear. */
    public static boolean start(ServerLevel level, BlockPos stand) {
        BlockPos center = isActive(level, stand) || level.getDifficulty() == Difficulty.PEACEFUL ? null : findPackPosition(level, stand);
        if (center == null) {
            return false;
        }
        int first = ServerConfig.RAID_MIN_WOLVES.get();
        int second = ServerConfig.RAID_MAX_WOLVES.get();
        int packSize = Mth.nextInt(level.getRandom(), Math.min(first, second), Math.max(first, second));
        SettlementRaid raid = new SettlementRaid(stand.immutable(), packSize, level.getGameTime());
        for (int i = 0; i < packSize; i++) {
            WolfEntity wolf = ModEntities.WOLF.get().create(level, EntitySpawnReason.EVENT);
            BlockPos pos = findWolfPosition(level, center);
            wolf.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
            wolf.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
            wolf.setRaidTarget(raid.stand);
            if (level.addFreshEntity(wolf)) {
                raid.wolves.add(wolf.getUUID());
            }
        }
        SettlementData data = SettlementData.get(level);
        data.raids.put(raid.stand, raid);
        data.setDirty();
        updateBossBar(level, raid);
        announce(raid, "raid.furry_world.started", ChatFormatting.RED);
        // The horn is far away, but everybody in the settlement hears it.
        playSound(raid, SoundEvents.RAID_HORN.value());
        return true;
    }

    /** Remembers a player who hurt one of the barbarians. */
    static void addDefender(ServerPlayer player, BlockPos stand) {
        SettlementData data = SettlementData.get(player.level());
        SettlementRaid raid = data.raids.get(stand);
        if (raid != null && raid.defenders.add(player.getUUID())) {
            data.setDirty();
        }
    }

    /** Called when a barbarian dies or disappears for good. */
    public static void removeWolf(ServerLevel level, BlockPos stand, UUID wolf) {
        SettlementData data = SettlementData.get(level);
        SettlementRaid raid = data.raids.get(stand);
        if (raid != null && raid.wolves.remove(wolf)) {
            data.setDirty();
        }
    }

    /** Returns the closest barbarian who still hides in the settlement of the guardian long after the raid has started. */
    @Nullable
    public static WolfEntity findRemainingRaider(ServerLevel level, BearEntity guardian) {
        SettlementRaid raid = SettlementData.get(level).raids.get(guardian.getHome());
        if (raid == null || level.getGameTime() - raid.startTime < GLOW_DELAY) {
            return null;
        }
        return raid.wolves.stream().map(level::getEntity).filter(WolfEntity.class::isInstance).map(WolfEntity.class::cast)
                .filter(wolf -> wolf.isAlive() && guardian.isWithinHome(wolf.blockPosition()))
                .min(Comparator.comparingDouble(guardian::distanceToSqr)).orElse(null);
    }

    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % TICKS_PER_SECOND == 0) {
            for (SettlementRaid raid : List.copyOf(SettlementData.get(level).raids.values())) {
                updateRaid(level, raid);
            }
            startNightRaids(level);
        }
    }

    private static void updateRaid(ServerLevel level, SettlementRaid raid) {
        updateBossBar(level, raid);
        long duration = level.getGameTime() - raid.startTime;
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            end(level, raid);
        } else if (raid.wolves.isEmpty()) {
            announce(raid, "raid.furry_world.repelled", ChatFormatting.GREEN);
            playSound(raid, SoundEvents.PLAYER_LEVELUP);
            for (UUID defender : raid.defenders) {
                Settlements.changeReputation(level, defender, raid.stand, ServerConfig.REPUTATION_RAID_REPELLED.get());
                if (level.getServer().getPlayerList().getPlayer(defender) instanceof ServerPlayer player) {
                    ModTriggers.DEED.get().trigger(player, Deed.REPEL_RAID);
                }
            }
            end(level, raid);
        } else if (duration >= (long) ServerConfig.RAID_MAX_DURATION.get() * TICKS_PER_SECOND) {
            announce(raid, "raid.furry_world.over", ChatFormatting.RED);
            end(level, raid);
        } else if (duration >= GLOW_DELAY) {
            for (UUID id : raid.wolves) {
                if (level.getEntity(id) instanceof WolfEntity wolf) {
                    wolf.addEffect(new MobEffectInstance(MobEffects.GLOWING, 2 * TICKS_PER_SECOND, 0, false, false));
                }
            }
        }
    }

    /** The remaining barbarians notice this themselves and become ordinary ones. */
    private static void end(ServerLevel level, SettlementRaid raid) {
        raid.bossBar.removeAllPlayers();
        SettlementData data = SettlementData.get(level);
        data.raids.remove(raid.stand);
        data.setDirty();
    }

    private static void updateBossBar(ServerLevel level, SettlementRaid raid) {
        raid.bossBar.setProgress(Math.clamp((float) raid.wolves.size() / raid.packSize, 0.0F, 1.0F));
        List<ServerPlayer> nearby = level.getPlayers(player -> raid.stand.closerToCenterThan(player.position(), BOSS_BAR_RADIUS));
        for (ServerPlayer player : List.copyOf(raid.bossBar.getPlayers())) {
            if (!nearby.contains(player)) {
                raid.bossBar.removePlayer(player);
            }
        }
        nearby.forEach(raid.bossBar::addPlayer);
    }

    private static void announce(SettlementRaid raid, String key, ChatFormatting color) {
        for (ServerPlayer player : raid.bossBar.getPlayers()) {
            player.sendOverlayMessage(Component.translatable(key).withStyle(color));
        }
    }

    private static void playSound(SettlementRaid raid, SoundEvent sound) {
        for (ServerPlayer player : raid.bossBar.getPlayers()) {
            player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.0F, 1.0F, player.getRandom().nextLong()));
        }
    }

    private static void startNightRaids(ServerLevel level) {
        long time = level.getDefaultClockTime() % SharedConstants.TICKS_PER_GAME_DAY;
        if (time < EARLIEST_START || time >= NIGHT_END || !level.getGameRules().get(GameRules.SPAWN_MOBS)
                || !level.getGameRules().get(GameRules.RAIDS)) {
            return;
        }
        SettlementData data = SettlementData.get(level);
        long today = Settlements.today(level);
        for (ServerPlayer player : level.getPlayers(player -> player.isAlive() && !player.isSpectator())) {
            Optional<BlockPos> stand = Settlements.findNearest(level, player.blockPosition(), ServerConfig.RAID_PLAYER_RADIUS.get())
                    .or(() -> Settlements.findContaining(level, player.blockPosition()));
            if (stand.isPresent() && data.raidDays.getOrDefault(stand.get(), -1L) != today
                    && Settlements.isInhabited(level, stand.get()) && isRaidPlanned(level, stand.get(), today, time) && start(level, stand.get())) {
                data.raidDays.put(stand.get(), today);
                data.setDirty();
            }
        }
    }

    /** Whether a raid happens tonight, and when, follows from the world, the settlement and the day. */
    private static boolean isRaidPlanned(ServerLevel level, BlockPos stand, long day, long time) {
        RandomSource random = RandomSource.create(level.getSeed() ^ Mth.murmurHash3Mixer(stand.hashCode()) * 31L ^ day * 341873128712L);
        return random.nextDouble() < ServerConfig.RAID_NIGHT_CHANCE.get() && time >= Mth.nextInt(random, EARLIEST_START, LATEST_START);
    }

    @Nullable
    private static BlockPos findPackPosition(ServerLevel level, BlockPos stand) {
        int distance = ServerConfig.RAID_SPAWN_DISTANCE.get();
        BlockPos outside = findPackPosition(level, stand, Math.max(distance, Settlements.getSize(level, stand).radius() + PACK_SPREAD));
        // The world may not be loaded that far.
        return outside != null ? outside : findPackPosition(level, stand, distance);
    }

    @Nullable
    private static BlockPos findPackPosition(ServerLevel level, BlockPos stand, int distance) {
        for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
            float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
            BlockPos pos = findGround(level, stand.getX() + Mth.floor(Mth.cos(angle) * distance), stand.getZ() + Mth.floor(Mth.sin(angle) * distance));
            if (pos != null && Math.abs(pos.getY() - stand.getY()) <= MAX_HEIGHT_DIFFERENCE) {
                return pos;
            }
        }
        return null;
    }

    private static BlockPos findWolfPosition(ServerLevel level, BlockPos center) {
        BlockPos pos = findGround(level, center.getX() + Mth.nextInt(level.getRandom(), -PACK_SPREAD, PACK_SPREAD),
                center.getZ() + Mth.nextInt(level.getRandom(), -PACK_SPREAD, PACK_SPREAD));
        return pos != null && Math.abs(pos.getY() - center.getY()) <= PACK_SPREAD ? pos : center;
    }

    @Nullable
    private static BlockPos findGround(ServerLevel level, int x, int z) {
        BlockPos column = new BlockPos(x, 0, z);
        if (!level.isPositionEntityTicking(column)) {
            return null;
        }
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
        return SpawnPlacements.isSpawnPositionOk(ModEntities.WOLF.get(), level, pos) && !level.getBlockState(pos.below()).is(BlockTags.LOGS) ? pos : null;
    }
}
