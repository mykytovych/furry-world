package io.github.mykytovych.furryworld.menu;

import io.github.mykytovych.furryworld.ServerConfig;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** An enchantment that a disenchantvil can move to a book, and its price in experience levels. */
public record EnchantmentOffer(Holder<Enchantment> enchantment, int level, int cost) {
    /** Always in the same order, because the server and the client tell offers apart by their index. Curses stay on the item. */
    public static List<EnchantmentOffer> of(ItemStack stack) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        // A book with a single enchantment is already what the player would get.
        if (stack.is(Items.ENCHANTED_BOOK) && enchantments.size() < 2) {
            return List.of();
        }
        return enchantments.entrySet().stream()
                .filter(entry -> !entry.getKey().is(EnchantmentTags.CURSE))
                .map(entry -> new EnchantmentOffer(entry.getKey(), entry.getIntValue(), costOf(entry.getKey().value(), entry.getIntValue())))
                .sorted(Comparator.comparing(offer -> offer.enchantment.getRegisteredName()))
                .toList();
    }

    /** Both numbers come from the enchantment itself, so enchantments of other mods get a fair price too. */
    private static int costOf(Enchantment enchantment, int level) {
        double cost = ServerConfig.DISENCHANTVIL_BASE_COST.get()
                + ServerConfig.DISENCHANTVIL_POWER_COST.get() * enchantment.getMinCost(level)
                + ServerConfig.DISENCHANTVIL_RARITY_COST.get() * (enchantment.getAnvilCost() - 1);
        return Math.clamp(Math.round(cost), 0, ServerConfig.DISENCHANTVIL_MAX_COST.get());
    }

    public Component displayName() {
        return Enchantment.getFullname(enchantment, level);
    }

    ItemStack createBook() {
        return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level));
    }

    void removeFrom(ItemStack stack) {
        EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.set(enchantment, 0));
    }
}
