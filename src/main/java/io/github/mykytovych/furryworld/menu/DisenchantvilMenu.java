package io.github.mykytovych.furryworld.menu;

import io.github.mykytovych.furryworld.ServerConfig;
import io.github.mykytovych.furryworld.advancement.Deed;
import io.github.mykytovych.furryworld.advancement.DeedTrigger;
import io.github.mykytovych.furryworld.block.DisenchantvilBlock;
import io.github.mykytovych.furryworld.registry.ModBlocks;
import io.github.mykytovych.furryworld.registry.ModMenus;
import io.github.mykytovych.furryworld.registry.ModTriggers;
import io.github.mykytovych.furryworld.world.ReputationEvents;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/** Moves one enchantment of an item to a book for experience levels. The player picks which one. */
public class DisenchantvilMenu extends AbstractContainerMenu {
    public static final int IMAGE_HEIGHT = 193;
    public static final int ITEM_SLOT = 0;
    public static final int BOOK_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INVENTORY_START = 3;
    private static final int HOTBAR_START = 30;
    private static final int INVENTORY_END = 39;
    private static final int NOTHING_SELECTED = -1;
    private static final double EXTRA_REACH = 4.0;

    private final ContainerLevelAccess access;
    private final Container inputs = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();
    private final DataSlot selected = DataSlot.standalone();
    private ItemStack lastItem = ItemStack.EMPTY;
    private List<EnchantmentOffer> offers = List.of();

    public DisenchantvilMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public DisenchantvilMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.DISENCHANTVIL.get(), containerId);
        this.access = access;
        addSlot(new Slot(inputs, ITEM_SLOT, 27, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isDisenchantable(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addSlot(new Slot(inputs, BOOK_SLOT, 76, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.BOOK);
            }
        });
        addSlot(new Slot(result, RESULT_SLOT, 134, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                EnchantmentOffer offer = getSelectedOffer();
                return offer != null && canAfford(player, offer);
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                moveEnchantment(player);
                super.onTake(player, stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, IMAGE_HEIGHT - 82 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, IMAGE_HEIGHT - 24));
        }
        selected.set(NOTHING_SELECTED);
        addDataSlot(selected);
    }

    /** Items with only curses fit too: the screen then explains why nothing can be moved. */
    private static boolean isDisenchantable(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) ? !EnchantmentOffer.of(stack).isEmpty() : EnchantmentHelper.hasAnyEnchantments(stack);
    }

    public static boolean canAfford(Player player, EnchantmentOffer offer) {
        return player.hasInfiniteMaterials() || player.experienceLevel >= offer.cost();
    }

    public List<EnchantmentOffer> getOffers() {
        return offers;
    }

    public int getSelectedIndex() {
        return selected.get();
    }

    @Nullable
    private EnchantmentOffer getSelectedOffer() {
        int index = selected.get();
        return index >= 0 && index < offers.size() ? offers.get(index) : null;
    }

    /** The player picked an enchantment from the list. */
    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (index < 0 || index >= offers.size()) {
            return false;
        }
        selected.set(index);
        updateResult();
        return true;
    }

    @Override
    public void slotsChanged(Container container) {
        ItemStack item = inputs.getItem(ITEM_SLOT);
        if (!ItemStack.matches(item, lastItem)) {
            lastItem = item.copy();
            offers = EnchantmentOffer.of(item);
            selected.set(NOTHING_SELECTED);
        }
        updateResult();
    }

    private void updateResult() {
        EnchantmentOffer offer = getSelectedOffer();
        boolean ready = offer != null && inputs.getItem(BOOK_SLOT).is(Items.BOOK);
        result.setItem(0, ready ? offer.createBook() : ItemStack.EMPTY);
        broadcastChanges();
    }

    private void moveEnchantment(Player player) {
        EnchantmentOffer offer = getSelectedOffer();
        if (offer == null) {
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            player.giveExperienceLevels(-offer.cost());
        }
        offer.removeFrom(inputs.getItem(ITEM_SLOT));
        inputs.removeItem(BOOK_SLOT, 1);
        access.execute((level, pos) -> {
            BlockState state = level.getBlockState(pos);
            boolean wearsOut = !player.hasInfiniteMaterials() && level.getRandom().nextDouble() < ServerConfig.DISENCHANTVIL_WEAR_CHANCE.get();
            level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
            boolean broke = wearsOut && state.getBlock() instanceof DisenchantvilBlock && DisenchantvilBlock.wearOut(level, pos, state);
            if (player instanceof ServerPlayer serverPlayer) {
                noticeDeeds(serverPlayer, (ServerLevel) level, pos, offer, broke);
            }
        });
    }

    private static void noticeDeeds(ServerPlayer player, ServerLevel level, BlockPos pos, EnchantmentOffer offer, boolean broke) {
        DeedTrigger trigger = ModTriggers.DEED.get();
        trigger.trigger(player, Deed.DISENCHANT);
        // A forge is the only building with this block. By now it may be chipped, unlike in the file of the building.
        if (ReputationEvents.isPartOfBuilding(level, pos, ModBlocks.DISENCHANTVIL.get().defaultBlockState())) {
            trigger.trigger(player, Deed.DISENCHANT_IN_FORGE);
        }
        if (!player.hasInfiniteMaterials() && offer.cost() > 0 && offer.cost() >= ServerConfig.DISENCHANTVIL_MAX_COST.get()) {
            trigger.trigger(player, Deed.DISENCHANT_AT_TOP_PRICE);
        }
        if (broke) {
            trigger.trigger(player, Deed.BREAK_DISENCHANTVIL);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < INVENTORY_START) {
            moved = moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, index == RESULT_SLOT);
        } else if (stack.is(Items.BOOK)) {
            moved = moveItemStackTo(stack, BOOK_SLOT, BOOK_SLOT + 1, false);
        } else if (isDisenchantable(stack) && !slots.get(ITEM_SLOT).hasItem()) {
            moved = moveItemStackTo(stack, ITEM_SLOT, ITEM_SLOT + 1, false);
        } else if (index < HOTBAR_START) {
            moved = moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false);
        } else {
            moved = moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }

    /** A double click must not take the book out of the result slot for free. */
    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).getBlock() instanceof DisenchantvilBlock
                && player.canInteractWithBlock(pos, EXTRA_REACH), true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, inputs));
    }
}
