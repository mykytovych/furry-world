package io.github.mykytovych.furryworld.block;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.menu.DisenchantvilMenu;
import io.github.mykytovych.furryworld.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An anvil that moves enchantments from items to books. It is not in the anvil tag: vanilla knows only the damaged
 * versions of its own anvil, so a fall would destroy this one at once.
 */
public class DisenchantvilBlock extends AnvilBlock {
    private static final MapCodec<AnvilBlock> CODEC = simpleCodec(DisenchantvilBlock::new);
    private static final float FALL_WEAR_CHANCE = 0.05F;

    public DisenchantvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<AnvilBlock> codec() {
        return CODEC;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((containerId, inventory, player) ->
                new DisenchantvilMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)), ModBlocks.DISENCHANTVIL.get().getName());
    }

    /** A fall wears it out with the same chance as a vanilla anvil. */
    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replacedState, FallingBlockEntity entity) {
        int distance = entity.getStartPos().getY() - pos.getY();
        if (distance > 1 && level.getRandom().nextFloat() < FALL_WEAR_CHANCE * distance) {
            wearOut(level, pos, state);
        }
        super.onLand(level, pos, state, replacedState, entity);
    }

    /** Chips the block, or breaks it when it is already damaged. Returns whether it broke. */
    public static boolean wearOut(Level level, BlockPos pos, BlockState state) {
        BlockState worn = nextStage(state);
        if (worn == null) {
            level.removeBlock(pos, false);
            level.levelEvent(LevelEvent.SOUND_ANVIL_BROKEN, pos, 0);
        } else {
            level.setBlock(pos, worn, Block.UPDATE_CLIENTS);
        }
        return worn == null;
    }

    @Nullable
    private static BlockState nextStage(BlockState state) {
        if (state.is(ModBlocks.DISENCHANTVIL)) {
            return ModBlocks.CHIPPED_DISENCHANTVIL.get().withPropertiesOf(state);
        }
        return state.is(ModBlocks.CHIPPED_DISENCHANTVIL) ? ModBlocks.DAMAGED_DISENCHANTVIL.get().withPropertiesOf(state) : null;
    }
}
