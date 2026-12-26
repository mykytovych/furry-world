package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, FurryWorld.MOD_ID);

    /** Protects like iron. It has no texture layers, because GeckoLib draws the whole model. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FURSUIT = MATERIALS.register("fursuit", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6, ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            14, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ModItems.OWONITE), List.of(), 0.0F, 0.0F));

    private ModArmorMaterials() {
    }
}
