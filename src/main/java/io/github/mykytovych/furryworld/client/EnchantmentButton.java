package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.menu.DisenchantvilMenu;
import io.github.mykytovych.furryworld.menu.EnchantmentOffer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** A row in the list of a disenchantvil: the name of an enchantment and its price. */
class EnchantmentButton extends Button {
    static final int HEIGHT = 13;
    private static final int PADDING = 3;
    private static final int COLOR_ROW = 0xFF0C4867;
    private static final int COLOR_HOVERED = 0xFF0B7280;
    private static final int COLOR_SELECTED = 0xFF119A86;
    private static final int COLOR_TEXT = 0xFFEAFFF4;
    private static final int COLOR_AFFORDABLE = 0xFF80FF20;
    private static final int COLOR_EXPENSIVE = 0xFFFF6060;

    private int cost;
    private boolean affordable;
    private boolean selected;

    EnchantmentButton(int x, int y, int width, OnPress onPress) {
        super(x, y, width, HEIGHT, Component.empty(), onPress, DEFAULT_NARRATION);
    }

    void update(EnchantmentOffer offer, boolean selected, LocalPlayer player) {
        boolean affordable = DisenchantvilMenu.canAfford(player, offer);
        Component name = offer.displayName();
        // A new tooltip every tick would never stay on the screen long enough.
        if (!name.equals(getMessage()) || cost != offer.cost() || this.affordable != affordable) {
            MutableComponent hint = Component.translatable("gui.furry_world.disenchantvil.cost", offer.cost());
            setMessage(name);
            setTooltip(Tooltip.create(Component.empty().append(name).append(CommonComponents.NEW_LINE)
                    .append(hint.withStyle(affordable ? ChatFormatting.GREEN : ChatFormatting.RED))));
        }
        this.cost = offer.cost();
        this.affordable = affordable;
        this.selected = selected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int right = getX() + getWidth();
        int color = selected ? COLOR_SELECTED : isHoveredOrFocused() ? COLOR_HOVERED : COLOR_ROW;
        graphics.fill(getX(), getY(), right, getY() + HEIGHT - 1, color);
        String price = Integer.toString(cost);
        int priceX = right - PADDING - font.width(price);
        int nameWidth = priceX - getX() - 2 * PADDING;
        graphics.drawString(font, shorten(font, getMessage().getString(), nameWidth), getX() + PADDING, getY() + 2, COLOR_TEXT);
        graphics.drawString(font, price, priceX, getY() + 2, affordable ? COLOR_AFFORDABLE : COLOR_EXPENSIVE);
    }

    private static String shorten(Font font, String text, int width) {
        String dots = CommonComponents.ELLIPSIS.getString();
        return font.width(text) <= width ? text : font.plainSubstrByWidth(text, width - font.width(dots)) + dots;
    }
}
