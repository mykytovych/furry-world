package io.github.mykytovych.furryworld.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furryworld.registry.ModStructures;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.CornerConstraint;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** A vanilla single piece in the style of its settlement that can also tell whether a block in the world is its own. */
public class SettlementPoolElement extends SinglePoolElement {
    public static final MapCodec<SettlementPoolElement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            templateCodec(), processorsCodec(), projectionCodec(), overrideLiquidSettingsCodec(), cornerConstraintCodec()
    ).apply(instance, SettlementPoolElement::new));

    protected SettlementPoolElement(Either<Identifier, StructureTemplate> template, Holder<StructureProcessorList> processors,
            StructureTemplatePool.Projection projection, Optional<LiquidSettings> overrideLiquidSettings,
            Optional<CornerConstraint> cornerConstraint) {
        super(template, processors, projection, overrideLiquidSettings, cornerConstraint);
    }

    /** The game calls this with the middle of the settlement as the last position, the same for all of its pieces. */
    @Override
    public boolean place(StructureTemplateManager templates, WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            BlockPos piecePos, BlockPos center, Rotation rotation, BoundingBox box, RandomSource random, LiquidSettings liquidSettings, boolean keepJigsaws) {
        StructurePlaceSettings settings = getSettings(rotation, box, liquidSettings, keepJigsaws)
                .addProcessor(new SettlementStyleProcessor(SettlementStyle.of(level.getLevel(), center)));
        return getTemplate(templates).placeInWorld(level, piecePos, center, settings, random, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private StructureTemplate getTemplate(StructureTemplateManager templates) {
        return template.map(templates::getOrEmpty, loaded -> loaded);
    }

    /** Works only for rigid pieces: the others follow the ground, and their blocks are not where the file says. */
    public boolean containsBlock(StructureTemplateManager templates, SettlementStyle style, BlockPos piecePos, Rotation rotation, BlockPos pos, Block block) {
        if (getProjection() != StructureTemplatePool.Projection.RIGID) {
            return false;
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
        return BuiltInRegistries.BLOCK.stream().filter(original -> style.canBecome(original, block))
                .flatMap(original -> getTemplate(templates).filterBlocks(piecePos, settings, original).stream())
                .anyMatch(info -> info.pos().equals(pos) && style.restyle(info.state(), pos).is(block));
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return ModStructures.SETTLEMENT_POOL_ELEMENT.get();
    }
}
