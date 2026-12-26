package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.item.FursuitPart;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** Shows a pattern on the stand and hands it out once the player is trusted enough. */
class PatternButton extends Button {
    static final int SIZE = 22;
    private static final int ITEM_SIZE = 16;
    private static final int ITEM_Z = 150;
    private static final int COLOR_LOCKED = 0xA0404040;

    private final FursuitPart part;
    private final ItemStack stack;
    private final boolean unlocked;

    PatternButton(int x, int y, FursuitPart part, boolean unlocked, OnPress onPress) {
        super(x, y, SIZE, SIZE, new ItemStack(part.pattern()).getHoverName(), onPress, DEFAULT_NARRATION);
        this.part = part;
        this.stack = new ItemStack(part.pattern());
        this.unlocked = unlocked;
    }

    /** There is no need for a second pattern of the same kind, because crafting does not use it up. */
    void update(LocalPlayer player) {
        boolean owned = player.getInventory().contains(stack);
        active = unlocked && !owned;
        MutableComponent hint;
        if (!unlocked) {
            hint = Component.translatable("gui.furry_world.stand.pattern.locked", part.level().displayName(), part.level().minPoints());
        } else {
            hint = Component.translatable(owned ? "gui.furry_world.stand.pattern.owned" : "gui.furry_world.stand.pattern.take");
        }
        setTooltip(Tooltip.create(ComponentUtils.formatList(
                List.of(stack.getHoverName(), hint.withStyle(ChatFormatting.GRAY)), CommonComponents.NEW_LINE)));
    }

    @Override
    public void renderString(GuiGraphics graphics, Font font, int color) {
        int x = getX() + (SIZE - ITEM_SIZE) / 2;
        int y = getY() + (SIZE - ITEM_SIZE) / 2;
        graphics.renderItem(stack, x, y);
        if (!unlocked) {
            graphics.fill(x, y, x + ITEM_SIZE, y + ITEM_SIZE, ITEM_Z + 50, COLOR_LOCKED);
        }
    }
}
