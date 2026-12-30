package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.item.FursuitItem;
import io.github.mykytovych.furryworld.item.FursuitPart;
import io.github.mykytovych.furryworld.item.FursuitPatternItem;
import io.github.mykytovych.furryworld.item.PawPickaxeItem;
import io.github.mykytovych.furryworld.item.StolenSackItem;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FurryWorld.MOD_ID);

    public static final DeferredItem<BlockItem> OWONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.OWONITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_OWONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_OWONITE_ORE);
    public static final DeferredItem<BlockItem> SETTLEMENT_STAND = ITEMS.registerSimpleBlockItem(ModBlocks.SETTLEMENT_STAND);
    public static final DeferredItem<Item> OWONITE = ITEMS.registerSimpleItem("owonite");
    public static final DeferredItem<BlockItem> OWONITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.OWONITE_BLOCK);

    public static final DeferredItem<SwordItem> OWONITE_SWORD = ITEMS.registerItem("owonite_sword",
            properties -> new SwordItem(ModTiers.OWONITE,
                    properties.attributes(SwordItem.createAttributes(ModTiers.OWONITE, 3, -2.4F))));

    public static final DeferredItem<PawPickaxeItem> OWONITE_PICKAXE = ITEMS.registerItem("owonite_pickaxe",
            properties -> new PawPickaxeItem(ModTiers.OWONITE,
                    properties.attributes(PickaxeItem.createAttributes(ModTiers.OWONITE, 1.0F, -2.8F))));

    public static final DeferredItem<AxeItem> OWONITE_AXE = ITEMS.registerItem("owonite_axe",
            properties -> new AxeItem(ModTiers.OWONITE,
                    properties.attributes(AxeItem.createAttributes(ModTiers.OWONITE, 5.5F, -3.05F))));

    public static final DeferredItem<ShovelItem> OWONITE_SHOVEL = ITEMS.registerItem("owonite_shovel",
            properties -> new ShovelItem(ModTiers.OWONITE,
                    properties.attributes(ShovelItem.createAttributes(ModTiers.OWONITE, 1.5F, -3.0F))));

    public static final DeferredItem<HoeItem> OWONITE_HOE = ITEMS.registerItem("owonite_hoe",
            properties -> new HoeItem(ModTiers.OWONITE,
                    properties.attributes(HoeItem.createAttributes(ModTiers.OWONITE, -2.5F, -0.5F))));

    public static final DeferredItem<BlockItem> UWUNITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.UWUNITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_UWUNITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_UWUNITE_ORE);
    public static final DeferredItem<Item> UWUNITE = ITEMS.registerSimpleItem("uwunite");
    public static final DeferredItem<BlockItem> UWUNITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.UWUNITE_BLOCK);

    public static final DeferredItem<SwordItem> UWUNITE_SWORD = ITEMS.registerItem("uwunite_sword",
            properties -> new SwordItem(ModTiers.UWUNITE,
                    properties.attributes(SwordItem.createAttributes(ModTiers.UWUNITE, 3, -2.4F))));

    public static final DeferredItem<PawPickaxeItem> UWUNITE_PICKAXE = ITEMS.registerItem("uwunite_pickaxe",
            properties -> new PawPickaxeItem(ModTiers.UWUNITE,
                    properties.attributes(PickaxeItem.createAttributes(ModTiers.UWUNITE, 1.0F, -2.8F))));

    public static final DeferredItem<AxeItem> UWUNITE_AXE = ITEMS.registerItem("uwunite_axe",
            properties -> new AxeItem(ModTiers.UWUNITE,
                    properties.attributes(AxeItem.createAttributes(ModTiers.UWUNITE, 5.0F, -3.0F))));

    public static final DeferredItem<ShovelItem> UWUNITE_SHOVEL = ITEMS.registerItem("uwunite_shovel",
            properties -> new ShovelItem(ModTiers.UWUNITE,
                    properties.attributes(ShovelItem.createAttributes(ModTiers.UWUNITE, 1.5F, -3.0F))));

    public static final DeferredItem<HoeItem> UWUNITE_HOE = ITEMS.registerItem("uwunite_hoe",
            properties -> new HoeItem(ModTiers.UWUNITE,
                    properties.attributes(HoeItem.createAttributes(ModTiers.UWUNITE, -3.5F, 0.0F))));

    public static final DeferredItem<BlockItem> TOTONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.TOTONITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TOTONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TOTONITE_ORE);
    public static final DeferredItem<Item> TOTONITE = ITEMS.registerSimpleItem("totonite");
    public static final DeferredItem<BlockItem> TOTONITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TOTONITE_BLOCK);
    public static final DeferredItem<BlockItem> DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.DISENCHANTVIL);
    public static final DeferredItem<BlockItem> CHIPPED_DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.CHIPPED_DISENCHANTVIL);
    public static final DeferredItem<BlockItem> DAMAGED_DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.DAMAGED_DISENCHANTVIL);

    public static final DeferredItem<SwordItem> TOTONITE_SWORD = ITEMS.registerItem("totonite_sword",
            properties -> new SwordItem(ModTiers.TOTONITE,
                    properties.attributes(SwordItem.createAttributes(ModTiers.TOTONITE, 3, -2.0F))));

    public static final DeferredItem<PawPickaxeItem> TOTONITE_PICKAXE = ITEMS.registerItem("totonite_pickaxe",
            properties -> new PawPickaxeItem(ModTiers.TOTONITE,
                    properties.attributes(PickaxeItem.createAttributes(ModTiers.TOTONITE, 1.0F, -2.8F))));

    public static final DeferredItem<AxeItem> TOTONITE_AXE = ITEMS.registerItem("totonite_axe",
            properties -> new AxeItem(ModTiers.TOTONITE,
                    properties.attributes(AxeItem.createAttributes(ModTiers.TOTONITE, 6.0F, -3.0F))));

    public static final DeferredItem<ShovelItem> TOTONITE_SHOVEL = ITEMS.registerItem("totonite_shovel",
            properties -> new ShovelItem(ModTiers.TOTONITE,
                    properties.attributes(ShovelItem.createAttributes(ModTiers.TOTONITE, 1.5F, -3.0F))));

    public static final DeferredItem<HoeItem> TOTONITE_HOE = ITEMS.registerItem("totonite_hoe",
            properties -> new HoeItem(ModTiers.TOTONITE,
                    properties.attributes(HoeItem.createAttributes(ModTiers.TOTONITE, -1.0F, -2.0F))));

    public static final Map<FursuitPart, DeferredItem<FursuitPatternItem>> FURSUIT_PATTERNS = registerForEachPart(
            part -> ITEMS.registerItem(part.itemName() + "_pattern", FursuitPatternItem::new, new Item.Properties().stacksTo(1)));

    public static final Map<FursuitPart, DeferredItem<FursuitItem>> FURSUIT = registerForEachPart(
            part -> ITEMS.registerItem(part.itemName(), properties -> new FursuitItem(part, properties)));

    public static final DeferredItem<StolenSackItem> STOLEN_SACK = ITEMS.registerItem("stolen_sack", StolenSackItem::new,
            new Item.Properties().stacksTo(16));

    public static final DeferredItem<DeferredSpawnEggItem> FOX_SPAWN_EGG = ITEMS.registerItem("fox_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.FOX, 0xD9702B, 0xFFEFD9, properties));

    public static final DeferredItem<DeferredSpawnEggItem> WOLF_SPAWN_EGG = ITEMS.registerItem("wolf_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.WOLF, 0x5E626C, 0xB03A32, properties));

    public static final DeferredItem<DeferredSpawnEggItem> DOG_SPAWN_EGG = ITEMS.registerItem("dog_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.DOG, 0x6FB98A, 0xE3BE6A, properties));

    public static final DeferredItem<DeferredSpawnEggItem> BEAR_SPAWN_EGG = ITEMS.registerItem("bear_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.BEAR, 0x6B4630, 0x2B9188, properties));

    public static final DeferredItem<DeferredSpawnEggItem> MOLE_SPAWN_EGG = ITEMS.registerItem("mole_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.MOLE, 0x34333D, 0xE0AB35, properties));

    public static final DeferredItem<DeferredSpawnEggItem> BEAVER_SPAWN_EGG = ITEMS.registerItem("beaver_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.BEAVER, 0x7A482C, 0xB23A32, properties));

    private ModItems() {
    }

    private static <T extends Item> Map<FursuitPart, DeferredItem<T>> registerForEachPart(Function<FursuitPart, DeferredItem<T>> register) {
        Map<FursuitPart, DeferredItem<T>> items = new EnumMap<>(FursuitPart.class);
        for (FursuitPart part : FursuitPart.values()) {
            items.put(part, register.apply(part));
        }
        return items;
    }
}
