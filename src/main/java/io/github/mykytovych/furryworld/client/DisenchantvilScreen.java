package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.menu.DisenchantvilMenu;
import io.github.mykytovych.furryworld.menu.EnchantmentOffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** The list of enchantments of an item. The player picks the one to move to a book. */
public class DisenchantvilScreen extends AbstractContainerScreen<DisenchantvilMenu> {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "textures/gui/container/disenchantvil.png");
    private static final int LIST_X = 9;
    private static final int LIST_Y = 44;
    private static final int LIST_WIDTH = 158;
    private static final int VISIBLE_ROWS = 4;
    private static final int LIST_HEIGHT = VISIBLE_ROWS * EnchantmentButton.HEIGHT - 1;
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int ICON_SIZE = 16;
    private static final int LINE_HEIGHT = 10;
    private static final int COLOR_HINT = 0xFF86EDC4;
    private static final int COLOR_SCROLLBAR = 0xFF2BCB9F;

    private final List<EnchantmentButton> rows = new ArrayList<>();
    private int firstRow;

    public DisenchantvilScreen(DisenchantvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, DEFAULT_IMAGE_WIDTH, DisenchantvilMenu.IMAGE_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int row = i;
            rows.add(addRenderableWidget(new EnchantmentButton(leftPos + LIST_X, topPos + LIST_Y + i * EnchantmentButton.HEIGHT,
                    LIST_WIDTH - SCROLLBAR_WIDTH - 1, pressed -> select(firstRow + row))));
        }
        updateRows();
    }

    @Override
    protected void containerTick() {
        updateRows();
    }

    private void select(int index) {
        if (menu.clickMenuButton(minecraft.player, index)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
            updateRows();
        }
    }

    private void updateRows() {
        List<EnchantmentOffer> offers = menu.getOffers();
        firstRow = Math.clamp(firstRow, 0, hiddenRows());
        for (int i = 0; i < rows.size(); i++) {
            int index = firstRow + i;
            EnchantmentButton row = rows.get(i);
            boolean used = index < offers.size();
            row.setVisible(used);
            if (used) {
                row.update(offers.get(index), index == menu.getSelectedIndex(), minecraft.player);
            }
        }
    }

    private int hiddenRows() {
        return Math.max(0, menu.getOffers().size() - VISIBLE_ROWS);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (hiddenRows() == 0 || scrollY == 0.0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        firstRow -= Mth.sign(scrollY);
        updateRows();
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        blit(graphics, 0, 0, 0, 0, imageWidth, imageHeight);
        extractSlotIcon(graphics, DisenchantvilMenu.ITEM_SLOT, 0);
        extractSlotIcon(graphics, DisenchantvilMenu.BOOK_SLOT, ICON_SIZE);
        if (hiddenRows() > 0) {
            int height = LIST_HEIGHT * VISIBLE_ROWS / menu.getOffers().size();
            int x = leftPos + LIST_X + LIST_WIDTH - SCROLLBAR_WIDTH;
            int y = topPos + LIST_Y + (LIST_HEIGHT - height) * firstRow / hiddenRows();
            graphics.fill(x, y, x + SCROLLBAR_WIDTH, y + height, COLOR_SCROLLBAR);
        }
    }

    /** The faint picture of what belongs in an empty slot. */
    private void extractSlotIcon(GuiGraphicsExtractor graphics, int index, int textureY) {
        if (!menu.getSlot(index).hasItem()) {
            blit(graphics, menu.getSlot(index).x, menu.getSlot(index).y, imageWidth, textureY, ICON_SIZE, ICON_SIZE);
        }
    }

    private void blit(GuiGraphicsExtractor graphics, int x, int y, int textureX, int textureY, int width, int height) {
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos + x, topPos + y, textureX, textureY, width, height, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        super.extractLabels(graphics);
        if (!menu.getOffers().isEmpty()) {
            return;
        }
        List<FormattedCharSequence> lines = font.split(describeEmptyList(), LIST_WIDTH - 12);
        int y = LIST_Y + (LIST_HEIGHT - lines.size() * LINE_HEIGHT) / 2 + 1;
        for (FormattedCharSequence line : lines) {
            graphics.text(font, line, LIST_X + (LIST_WIDTH - font.width(line)) / 2, y, COLOR_HINT, false);
            y += LINE_HEIGHT;
        }
    }

    private Component describeEmptyList() {
        if (!menu.getSlot(DisenchantvilMenu.ITEM_SLOT).hasItem()) {
            return Component.translatable("gui.furry_world.disenchantvil.empty");
        }
        boolean cursed = EnchantmentHelper.hasAnyEnchantments(menu.getSlot(DisenchantvilMenu.ITEM_SLOT).getItem());
        return Component.translatable(cursed ? "gui.furry_world.disenchantvil.only_curses" : "gui.furry_world.disenchantvil.done");
    }
}
