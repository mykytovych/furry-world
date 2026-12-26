package io.github.mykytovych.furryworld.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** A vanilla single piece that can also tell whether a block in the world is its own. */
public class SettlementPoolElement extends SinglePoolElement {
    public static final MapCodec<SettlementPoolElement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec()
    ).apply(instance, SettlementPoolElement::new));

    protected SettlementPoolElement(Either<ResourceLocation, StructureTemplate> template, Holder<StructureProcessorList> processors,
            StructureTemplatePool.Projection projection, Optional<LiquidSettings> overrideLiquidSettings) {
        super(template, processors, projection, overrideLiquidSettings);
    }

    /** Works only for rigid pieces: the others follow the ground, and their blocks are not where the file says. */
    public boolean containsBlock(StructureTemplateManager templates, BlockPos piecePos, Rotation rotation, BlockPos pos, Block block) {
        return getProjection() == StructureTemplatePool.Projection.RIGID
                && template.map(templates::getOrCreate, loaded -> loaded)
                        .filterBlocks(piecePos, new StructurePlaceSettings().setRotation(rotation), block).stream()
                        .anyMatch(info -> info.pos().equals(pos));
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return ModStructures.SETTLEMENT_POOL_ELEMENT.get();
    }
}
