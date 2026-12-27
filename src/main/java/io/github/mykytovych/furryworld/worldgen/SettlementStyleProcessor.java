package io.github.mykytovych.furryworld.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/** Replaces the blocks of a structure with those of a settlement style. */
public final class SettlementStyleProcessor extends StructureProcessor {
    public static final MapCodec<SettlementStyleProcessor> CODEC =
            SettlementStyle.CODEC.fieldOf("style").xmap(SettlementStyleProcessor::new, processor -> processor.style);

    private final SettlementStyle style;

    public SettlementStyleProcessor(SettlementStyle style) {
        this.style = style;
    }

    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos pos,
            StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo current, StructurePlaceSettings settings,
            @Nullable StructureTemplate template) {
        return new StructureTemplate.StructureBlockInfo(current.pos(), style.restyle(current.state()), current.nbt());
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructures.SETTLEMENT_STYLE_PROCESSOR.get();
    }
}
