package io.github.mykytovych.furryworld.entity;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.entity.ai.CollectLootGoal;
import io.github.mykytovych.furryworld.entity.ai.FleeFromBarbarianGoal;
import io.github.mykytovych.furryworld.entity.ai.FollowOwnerGoal;
import io.github.mykytovych.furryworld.entity.ai.HideInBuildingGoal;
import io.github.mykytovych.furryworld.registry.ModAttachments;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.jetbrains.annotations.Nullable;

/**
 * An unemployed settlement resident. He wanders around and hides in houses at night. A friend of the settlement can take him
 * along: then he follows the player, picks up loot and brings it over.
 */
public class FoxEntity extends ResidentEntity<FoxVariant> implements InventoryCarrier {
    private static final String OWNER_KEY = "Owner";
    private static final String WAITING_KEY = "Waiting";
    private static final int BAG_SIZE = 9;
    private static final double HAND_OVER_DISTANCE = 3.5;
    private static final int HAND_OVER_INTERVAL = 10;
    private static final int OWNER_CHECK_INTERVAL = 20;
    private static final int TELEPORT_ATTEMPTS = 20;
    private static final int TELEPORT_SPREAD = 4;
    private static final int HOMECOMING_ATTEMPTS = 100;
    private static final int HOMECOMING_SPREAD = 8;
    private static final EntityDataAccessor<Boolean> COMPANION =
            SynchedEntityData.defineId(FoxEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer bag = new SimpleContainer(BAG_SIZE);
    /** The player he travels with. Only the server knows him. */
    @Nullable
    private UUID owner;
    private boolean waiting;

    public FoxEntity(EntityType<? extends FoxEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new FleeFromBarbarianGoal(this));
        goalSelector.addGoal(2, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new HideInBuildingGoal(this));
        goalSelector.addGoal(4, new CollectLootGoal(this, 1.4));
        goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.4));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override
            public boolean canUse() {
                return !isCompanion() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COMPANION, false);
    }

    /** Whether he travels with a player instead of living in his settlement. */
    public boolean isCompanion() {
        return entityData.get(COMPANION);
    }

    @Override
    public boolean isAwayFromHome() {
        return isCompanion();
    }

    /** The player he should follow now, or null if he waits, lives at home or the player is not around. */
    @Nullable
    public Player getActiveOwner() {
        if (owner == null || waiting) {
            return null;
        }
        Player player = level().getPlayerByUUID(owner);
        return player != null && player.isAlive() && !player.isSpectator() ? player : null;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            getLookControl().setLookAt(player);
            serverPlayer.displayClientMessage(talkTo(serverPlayer), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    /** Does what the player asks for and returns the answer. */
    private Component talkTo(ServerPlayer player) {
        if (player.getUUID().equals(owner)) {
            if (player.isSecondaryUseActive()) {
                goHome();
                return Component.translatable("message.furry_world.companion.sent_home");
            }
            waiting = !waiting;
            getNavigation().stop();
            return Component.translatable(waiting ? "message.furry_world.companion.waits" : "message.furry_world.companion.follows");
        }
        if (owner != null) {
            return Component.translatable("message.furry_world.companion.busy");
        }
        if (getHome() == null) {
            return Component.translatable("message.furry_world.companion.no_settlement");
        }
        if (!isTrusted(player)) {
            return Component.translatable("message.furry_world.companion.not_friend", ReputationLevel.FRIEND.minPoints());
        }
        owner = player.getUUID();
        waiting = false;
        entityData.set(COMPANION, true);
        clearRestriction();
        player.setData(ModAttachments.COMPANION, getUUID());
        playSound(SoundEvents.FOX_AMBIENT);
        return Component.translatable("message.furry_world.companion.joined");
    }

    private boolean isTrusted(ServerPlayer player) {
        return getHome() != null && ReputationLevel.of(Settlements.getReputation((ServerLevel) level(), getHome(), player.getUUID()))
                .compareTo(ReputationLevel.FRIEND) >= 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (owner == null) {
            return;
        }
        if (tickCount % OWNER_CHECK_INTERVAL == 0 && level().getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer player) {
            if (!player.getData(ModAttachments.COMPANION).equals(getUUID())) {
                goHome();
                return;
            }
            if (!isTrusted(player)) {
                player.displayClientMessage(Component.translatable("message.furry_world.companion.left"), true);
                goHome();
                return;
            }
        }
        if (tickCount % HAND_OVER_INTERVAL == 0 && !bag.isEmpty() && level().getPlayerByUUID(owner) instanceof Player player
                && player.isAlive() && !player.isSpectator() && closerThan(player, HAND_OVER_DISTANCE)) {
            handOver(player);
        }
    }

    private void handOver(Player player) {
        boolean gaveSomething = false;
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            gaveSomething |= !stack.isEmpty() && player.getInventory().add(stack);
        }
        if (gaveSomething) {
            bag.setChanged();
            level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, getSoundSource(), 0.3F, 1.2F);
        }
    }

    /** Whether his bag has something the player has room for. */
    public boolean hasItemsFor(Player player) {
        return bag.hasAnyMatching(stack -> !stack.isEmpty()
                && (player.getInventory().getFreeSlot() >= 0 || player.getInventory().getSlotWithRemainingSpace(stack) >= 0));
    }

    public void collect(ItemEntity item) {
        InventoryCarrier.pickUpItem(this, this, item);
    }

    /** Leaves the player and returns to the settlement. If it is far away, he disappears here and appears there. */
    private void goHome() {
        bag.removeAllItems().forEach(this::spawnAtLocation);
        owner = null;
        waiting = false;
        entityData.set(COMPANION, false);
        getNavigation().stop();
        BlockPos home = getHome();
        if (home == null) {
            return;
        }
        int radius = ServerConfig.SETTLEMENT_RADIUS.get();
        restrictTo(home, radius);
        if (!home.closerToCenterThan(position(), radius)) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 15, 0.3, 0.5, 0.3, 0.02);
            if (!teleportAround(home, HOMECOMING_SPREAD, HOMECOMING_ATTEMPTS)) {
                teleportTo(home.getX() + 0.5, home.getY() + 2.0, home.getZ() + 0.5);
            }
        }
    }

    public void teleportNear(BlockPos pos) {
        teleportAround(pos, TELEPORT_SPREAD, TELEPORT_ATTEMPTS);
    }

    private boolean teleportAround(BlockPos center, int spread, int attempts) {
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos pos = center.offset(Mth.nextInt(getRandom(), -spread, spread), Mth.nextInt(getRandom(), -2, 2), Mth.nextInt(getRandom(), -spread, spread));
            if (pos.distManhattan(center) >= 2 && WalkNodeEvaluator.getPathTypeStatic(this, pos) == PathType.WALKABLE
                    && level().noCollision(this, getBoundingBox().move(pos.getBottomCenter().subtract(position())))) {
                getNavigation().stop();
                resetFallDistance();
                teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                return true;
            }
        }
        return false;
    }

    /** The player cannot hurt his own companion, for example with a wide sword swing. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return owner != null && source.getEntity() != null && source.getEntity().getUUID().equals(owner) || super.isInvulnerableTo(source);
    }

    /** A companion does not die from monsters or accidents: he drops his bag and flees home to recover. */
    @Override
    public void die(DamageSource source) {
        if (owner == null || getHome() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getEntity() instanceof Player) {
            super.die(source);
            return;
        }
        if (level().getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.furry_world.companion.fled"), true);
        }
        removeAllEffects();
        clearFire();
        setHealth(1.0F);
        goHome();
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        bag.removeAllItems().forEach(this::spawnAtLocation);
    }

    @Override
    public SimpleContainer getInventory() {
        return bag;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        writeInventoryToTag(tag, registryAccess());
        if (owner != null) {
            tag.putUUID(OWNER_KEY, owner);
            tag.putBoolean(WAITING_KEY, waiting);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        readInventoryFromTag(tag, registryAccess());
        if (tag.hasUUID(OWNER_KEY)) {
            owner = tag.getUUID(OWNER_KEY);
            waiting = tag.getBoolean(WAITING_KEY);
            entityData.set(COMPANION, true);
            clearRestriction();
        }
    }

    @Override
    protected FoxVariant[] variants() {
        return FoxVariant.values();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
