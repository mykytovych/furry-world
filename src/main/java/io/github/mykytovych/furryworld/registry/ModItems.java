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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FurryWorld.MOD_ID);

    public static final DeferredItem<BlockItem> OWONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.OWONITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_OWONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_OWONITE_ORE);
    public static final DeferredItem<BlockItem> SETTLEMENT_STAND = ITEMS.registerSimpleBlockItem(ModBlocks.SETTLEMENT_STAND);
    public static final DeferredItem<Item> OWONITE = ITEMS.registerSimpleItem("owonite");
    public static final DeferredItem<BlockItem> OWONITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.OWONITE_BLOCK);

    public static final DeferredItem<Item> OWONITE_SWORD = ITEMS.registerItem("owonite_sword",
            Item::new, properties -> properties.sword(ModTiers.OWONITE, 3.0F, -2.4F));

    public static final DeferredItem<PawPickaxeItem> OWONITE_PICKAXE = ITEMS.registerItem("owonite_pickaxe",
            PawPickaxeItem::new, properties -> properties.pickaxe(ModTiers.OWONITE, 1.0F, -2.8F));

    public static final DeferredItem<Item> OWONITE_AXE = ITEMS.registerItem("owonite_axe",
            Item::new, properties -> properties.axe(ModTiers.OWONITE, 5.5F, -3.05F));

    public static final DeferredItem<Item> OWONITE_SHOVEL = ITEMS.registerItem("owonite_shovel",
            Item::new, properties -> properties.shovel(ModTiers.OWONITE, 1.5F, -3.0F));

    public static final DeferredItem<Item> OWONITE_HOE = ITEMS.registerItem("owonite_hoe",
            Item::new, properties -> properties.hoe(ModTiers.OWONITE, -2.5F, -0.5F));

    public static final DeferredItem<BlockItem> UWUNITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.UWUNITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_UWUNITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_UWUNITE_ORE);
    public static final DeferredItem<Item> UWUNITE = ITEMS.registerSimpleItem("uwunite");
    public static final DeferredItem<BlockItem> UWUNITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.UWUNITE_BLOCK);

    public static final DeferredItem<Item> UWUNITE_SWORD = ITEMS.registerItem("uwunite_sword",
            Item::new, properties -> properties.sword(ModTiers.UWUNITE, 3.0F, -2.4F));

    public static final DeferredItem<PawPickaxeItem> UWUNITE_PICKAXE = ITEMS.registerItem("uwunite_pickaxe",
            PawPickaxeItem::new, properties -> properties.pickaxe(ModTiers.UWUNITE, 1.0F, -2.8F));

    public static final DeferredItem<Item> UWUNITE_AXE = ITEMS.registerItem("uwunite_axe",
            Item::new, properties -> properties.axe(ModTiers.UWUNITE, 5.0F, -3.0F));

    public static final DeferredItem<Item> UWUNITE_SHOVEL = ITEMS.registerItem("uwunite_shovel",
            Item::new, properties -> properties.shovel(ModTiers.UWUNITE, 1.5F, -3.0F));

    public static final DeferredItem<Item> UWUNITE_HOE = ITEMS.registerItem("uwunite_hoe",
            Item::new, properties -> properties.hoe(ModTiers.UWUNITE, -3.5F, 0.0F));

    public static final DeferredItem<BlockItem> TOTONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.TOTONITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TOTONITE_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TOTONITE_ORE);
    public static final DeferredItem<Item> TOTONITE = ITEMS.registerSimpleItem("totonite");
    public static final DeferredItem<BlockItem> TOTONITE_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.TOTONITE_BLOCK);
    public static final DeferredItem<BlockItem> DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.DISENCHANTVIL);
    public static final DeferredItem<BlockItem> CHIPPED_DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.CHIPPED_DISENCHANTVIL);
    public static final DeferredItem<BlockItem> DAMAGED_DISENCHANTVIL = ITEMS.registerSimpleBlockItem(ModBlocks.DAMAGED_DISENCHANTVIL);

    public static final DeferredItem<Item> TOTONITE_SWORD = ITEMS.registerItem("totonite_sword",
            Item::new, properties -> properties.sword(ModTiers.TOTONITE, 3.0F, -2.0F));

    public static final DeferredItem<PawPickaxeItem> TOTONITE_PICKAXE = ITEMS.registerItem("totonite_pickaxe",
            PawPickaxeItem::new, properties -> properties.pickaxe(ModTiers.TOTONITE, 1.0F, -2.8F));

    public static final DeferredItem<Item> TOTONITE_AXE = ITEMS.registerItem("totonite_axe",
            Item::new, properties -> properties.axe(ModTiers.TOTONITE, 6.0F, -3.0F));

    public static final DeferredItem<Item> TOTONITE_SHOVEL = ITEMS.registerItem("totonite_shovel",
            Item::new, properties -> properties.shovel(ModTiers.TOTONITE, 1.5F, -3.0F));

    public static final DeferredItem<Item> TOTONITE_HOE = ITEMS.registerItem("totonite_hoe",
            Item::new, properties -> properties.hoe(ModTiers.TOTONITE, -1.0F, -2.0F));

    public static final Map<FursuitPart, DeferredItem<FursuitPatternItem>> FURSUIT_PATTERNS = registerForEachPart(
            part -> ITEMS.registerItem(part.itemName() + "_pattern", FursuitPatternItem::new, properties -> properties.stacksTo(1)));

    public static final Map<FursuitPart, DeferredItem<FursuitItem>> FURSUIT = registerForEachPart(
            part -> ITEMS.registerItem(part.itemName(), properties -> new FursuitItem(part, properties)));

    public static final DeferredItem<StolenSackItem> STOLEN_SACK = ITEMS.registerItem("stolen_sack", StolenSackItem::new,
            properties -> properties.stacksTo(16));

    public static final DeferredItem<SpawnEggItem> FOX_SPAWN_EGG = ITEMS.registerItem("fox_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.FOX.get()));

    public static final DeferredItem<SpawnEggItem> WOLF_SPAWN_EGG = ITEMS.registerItem("wolf_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.WOLF.get()));

    public static final DeferredItem<SpawnEggItem> DOG_SPAWN_EGG = ITEMS.registerItem("dog_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.DOG.get()));

    public static final DeferredItem<SpawnEggItem> BEAR_SPAWN_EGG = ITEMS.registerItem("bear_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.BEAR.get()));

    public static final DeferredItem<SpawnEggItem> MOLE_SPAWN_EGG = ITEMS.registerItem("mole_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.MOLE.get()));

    public static final DeferredItem<SpawnEggItem> BEAVER_SPAWN_EGG = ITEMS.registerItem("beaver_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.BEAVER.get()));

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
