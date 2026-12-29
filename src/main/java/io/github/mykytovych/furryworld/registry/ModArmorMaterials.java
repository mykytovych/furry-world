package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModArmorMaterials {
    /** Protects like iron and lasts as long. GeckoLib draws the whole model, so the asset has no layers. */
    public static final ArmorMaterial FURSUIT = new ArmorMaterial(15,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            14, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ModTags.OWONITE_GEMS,
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(FurryWorld.MOD_ID, "fursuit")));

    private ModArmorMaterials() {
    }
}
