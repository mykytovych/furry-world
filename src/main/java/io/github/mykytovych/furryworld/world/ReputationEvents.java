package io.github.mykytovych.furryworld.world;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.registry.ModTags;
import io.github.mykytovych.furryworld.worldgen.SettlementPoolElement;
import io.github.mykytovych.furryworld.worldgen.SettlementStructure;
import io.github.mykytovych.furryworld.worldgen.SettlementStyle;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/** Changes the reputation for what players do in the world. Players in creative mode are left alone. */
@EventBusSubscriber(modid = FurryWorld.MOD_ID)
public final class ReputationEvents {
    /** Set in the structure files on chests that belong to a settlement. */
    private static final String SETTLEMENT_CHEST_KEY = "furry_world:settlement_chest";
    private static final Map<UUID, OpenChest> OPEN_CHESTS = new HashMap<>();

    private ReputationEvents() {
    }

    @SubscribeEvent
    static void onDamage(LivingDamageEvent.Post event) {
        // The last blow is handled by onDeath.
        if (event.getEntity() instanceof ResidentEntity<?> resident && resident.isAlive() && event.getNewDamage() > 0) {
            changeForResident(resident, event.getSource().getEntity(), -ServerConfig.REPUTATION_RESIDENT_HIT.get());
        } else if (event.getEntity() instanceof WolfEntity wolf && wolf.getRaidTarget() != null && isJudged(event.getSource().getEntity())) {
            SettlementRaids.addDefender((ServerPlayer) event.getSource().getEntity(), wolf.getRaidTarget());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onDeath(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (event.getEntity() instanceof ResidentEntity<?> resident) {
            changeForResident(resident, killer, -ServerConfig.REPUTATION_RESIDENT_KILL.get());
        } else if (event.getEntity() instanceof WolfEntity wolf && isJudged(killer)) {
            ServerPlayer player = (ServerPlayer) killer;
            Settlements.findNearest(player.serverLevel(), wolf.blockPosition(), ServerConfig.REPUTATION_WOLF_KILL_RADIUS.get())
                    .or(() -> Settlements.findContaining(player.serverLevel(), wolf.blockPosition()))
                    .ifPresent(stand -> Settlements.changeReputation(player, stand, ServerConfig.REPUTATION_WOLF_KILL.get()));
        }
    }

    private static void changeForResident(ResidentEntity<?> resident, @Nullable Entity attacker, int change) {
        if (resident.getHome() != null && isJudged(attacker)) {
            Settlements.changeReputation((ServerPlayer) attacker, resident.getHome(), change);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!isJudged(event.getPlayer()) || event.getState().is(ModTags.SETTLEMENT_GROUND)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getPlayer();
        ServerLevel level = player.serverLevel();
        if (!isPartOfBuilding(level, event.getPos(), event.getState())) {
            return;
        }
        int change = -ServerConfig.REPUTATION_BLOCK_BREAK.get();
        RandomizableContainerBlockEntity chest = findSettlementChest(level, event.getPos());
        if (chest != null) {
            chest.unpackLootTable(player);
            change -= countItems(chest).size() * ServerConfig.REPUTATION_THEFT.get();
        }
        changeForPlace(player, event.getPos(), change);
    }

    /** Compares the block with the structure file, so blocks placed by players do not count. */
    private static boolean isPartOfBuilding(ServerLevel level, BlockPos pos, BlockState state) {
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos, structure -> structure.value() instanceof SettlementStructure);
        if (!start.isValid()) {
            return false;
        }
        SettlementStyle style = SettlementStyle.of(level, start.getPieces().getFirst().getBoundingBox());
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof PoolElementStructurePiece poolPiece && piece.getBoundingBox().isInside(pos)
                    && poolPiece.getElement() instanceof SettlementPoolElement element
                    && element.containsBlock(level.getStructureManager(), style, poolPiece.getPosition(), poolPiece.getRotation(), pos, state.getBlock())) {
                return true;
            }
        }
        return false;
    }

    /** Remembers which chest the player is about to open. The menu itself does not tell where it comes from. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && isJudged(player)) {
            RandomizableContainerBlockEntity chest = findSettlementChest(player.serverLevel(), event.getPos());
            if (chest != null) {
                OPEN_CHESTS.put(player.getUUID(), new OpenChest(chest, null));
            } else {
                OPEN_CHESTS.remove(player.getUUID());
            }
        }
    }

    @SubscribeEvent
    static void onContainerOpen(PlayerContainerEvent.Open event) {
        OpenChest open = OPEN_CHESTS.remove(event.getEntity().getUUID());
        if (open != null && event.getContainer() instanceof ChestMenu && !event.getEntity().level().isClientSide()) {
            OPEN_CHESTS.put(event.getEntity().getUUID(), new OpenChest(open.chest, countItems(open.chest)));
        }
    }

    @SubscribeEvent
    static void onContainerClose(PlayerContainerEvent.Close event) {
        punishTheft(event.getEntity());
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        punishTheft(event.getEntity());
    }

    /** Every kind of item that became fewer counts as one stolen thing, no matter how many of it are missing. */
    private static void punishTheft(Player player) {
        OpenChest open = OPEN_CHESTS.remove(player.getUUID());
        if (open == null || open.items == null || !isJudged(player)) {
            return;
        }
        Map<Item, Integer> left = countItems(open.chest);
        long stolen = open.items.entrySet().stream().filter(entry -> left.getOrDefault(entry.getKey(), 0) < entry.getValue()).count();
        changeForPlace((ServerPlayer) player, open.chest.getBlockPos(), (int) -stolen * ServerConfig.REPUTATION_THEFT.get());
    }

    private static void changeForPlace(ServerPlayer player, BlockPos pos, int change) {
        Settlements.findContaining(player.serverLevel(), pos)
                .ifPresent(stand -> Settlements.changeReputation(player, stand, change));
    }

    /** Also finds the chest when the player clicked another one that was attached to it. */
    @Nullable
    private static RandomizableContainerBlockEntity findSettlementChest(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest && chest.getPersistentData().getBoolean(SETTLEMENT_CHEST_KEY)) {
            return chest;
        }
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                && level.getBlockEntity(pos.relative(ChestBlock.getConnectedDirection(state))) instanceof RandomizableContainerBlockEntity chest
                && chest.getPersistentData().getBoolean(SETTLEMENT_CHEST_KEY)) {
            return chest;
        }
        return null;
    }

    private static Map<Item, Integer> countItems(Container container) {
        Map<Item, Integer> counts = new HashMap<>();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (!stack.isEmpty()) {
                counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
        }
        return counts;
    }

    private static boolean isJudged(@Nullable Entity entity) {
        return entity instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator();
    }

    /** @param items what was inside when the chest was opened, or null while it is not open yet */
    private record OpenChest(RandomizableContainerBlockEntity chest, @Nullable Map<Item, Integer> items) {
    }
}
