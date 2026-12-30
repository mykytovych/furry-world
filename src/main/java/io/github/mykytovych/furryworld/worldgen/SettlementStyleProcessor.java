package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Replaces the blocks of a structure with those of a settlement style. */
public final class SettlementStyleProcessor implements StructureProcessor {
    public static final MapCodec<SettlementStyleProcessor> CODEC =
            SettlementStyle.CODEC.fieldOf("style").xmap(SettlementStyleProcessor::new, processor -> processor.style);

    private final SettlementStyle style;

    public SettlementStyleProcessor(SettlementStyle style) {
        this.style = style;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos targetPos, BlockPos referencePos, BlockPos templatePos,
            StructureTemplate.StructureBlockInfo current, StructurePlaceSettings settings) {
        return new StructureTemplate.StructureBlockInfo(current.pos(), style.restyle(current.state(), current.pos()), current.nbt());
    }

    @Override
    public MapCodec<SettlementStyleProcessor> codec() {
        return CODEC;
    }
}
