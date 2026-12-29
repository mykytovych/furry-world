package io.github.mykytovych.furryworld.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** What a barbarian took from a settlement. The stand takes it back for reputation. */
public class StolenSackItem extends Item {
    public StolenSackItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.furry_world.stolen_sack").withStyle(ChatFormatting.GRAY));
    }
}
