package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import io.github.mykytovych.furryworld.block.DisenchantvilBlock;
import io.github.mykytovych.furryworld.block.SettlementStandBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FurryWorld.MOD_ID);

    public static final DeferredBlock<DropExperienceBlock> OWONITE_ORE = BLOCKS.registerBlock("owonite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), properties -> properties
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F));

    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_OWONITE_ORE = BLOCKS.registerBlock("deepslate_owonite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), properties -> properties
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(BlockSoundSets.DEEPSLATE));

    public static final DeferredBlock<DropExperienceBlock> UWUNITE_ORE = BLOCKS.registerBlock("uwunite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties), properties -> properties
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F));

    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_UWUNITE_ORE = BLOCKS.registerBlock("deepslate_uwunite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties), properties -> properties
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(BlockSoundSets.DEEPSLATE));

    public static final DeferredBlock<DropExperienceBlock> TOTONITE_ORE = BLOCKS.registerBlock("totonite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), properties -> properties
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F));

    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_TOTONITE_ORE = BLOCKS.registerBlock("deepslate_totonite_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), properties -> properties
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(BlockSoundSets.DEEPSLATE));

    public static final DeferredBlock<Block> OWONITE_BLOCK = registerMineralBlock("owonite_block", MapColor.COLOR_PINK);
    public static final DeferredBlock<Block> UWUNITE_BLOCK = registerMineralBlock("uwunite_block", MapColor.COLOR_ORANGE);
    public static final DeferredBlock<Block> TOTONITE_BLOCK = registerMineralBlock("totonite_block", MapColor.EMERALD);

    public static final DeferredBlock<DisenchantvilBlock> DISENCHANTVIL = registerDisenchantvil("disenchantvil");
    public static final DeferredBlock<DisenchantvilBlock> CHIPPED_DISENCHANTVIL = registerDisenchantvil("chipped_disenchantvil");
    public static final DeferredBlock<DisenchantvilBlock> DAMAGED_DISENCHANTVIL = registerDisenchantvil("damaged_disenchantvil");

    /** It cannot be broken in survival: every settlement always keeps its stand. */
    public static final DeferredBlock<SettlementStandBlock> SETTLEMENT_STAND = BLOCKS.registerBlock("settlement_stand",
            SettlementStandBlock::new, properties -> properties
                    .mapColor(MapColor.WOOD)
                    .sound(BlockSoundSets.WOOD)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE));

    private ModBlocks() {
    }

    /** As hard as vanilla blocks of iron, gold or diamond. */
    private static DeferredBlock<Block> registerMineralBlock(String name, MapColor color) {
        return BLOCKS.registerSimpleBlock(name, properties -> properties
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 6.0F)
                .sound(BlockSoundSets.METAL));
    }

    /** The same numbers as in the vanilla anvil. */
    private static DeferredBlock<DisenchantvilBlock> registerDisenchantvil(String name) {
        return BLOCKS.registerBlock(name, DisenchantvilBlock::new, properties -> properties
                .mapColor(MapColor.EMERALD)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 1200.0F)
                .sound(BlockSoundSets.ANVIL)
                .pushReaction(PushReaction.IMMOVEABLE));
    }
}
