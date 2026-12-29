package io.github.mykytovych.furryworld.block;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furryworld.registry.ModItems;
import io.github.mykytovych.furryworld.world.SettlementRequests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** The notice board in the middle of a settlement, three blocks wide and two high. Its main part marks where the settlement is. */
public class SettlementStandBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SettlementStandBlock> CODEC = simpleCodec(SettlementStandBlock::new);
    public static final EnumProperty<StandPart> PART = EnumProperty.create("part", StandPart.class);
    private static final VoxelShape SHAPE_NORTH_SOUTH = Block.box(0, 0, 5, 16, 16, 11);
    private static final VoxelShape SHAPE_EAST_WEST = Block.box(5, 0, 0, 11, 16, 16);

    public SettlementStandBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, StandPart.MAIN));
    }

    @Override
    protected MapCodec<SettlementStandBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        for (StandPart part : StandPart.values()) {
            BlockPos pos = part.offsetFromMain(context.getClickedPos(), facing);
            if (context.getLevel().isOutsideBuildHeight(pos) || !context.getLevel().getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            for (StandPart part : StandPart.values()) {
                level.setBlockAndUpdate(part.offsetFromMain(pos, state.getValue(FACING)), state.setValue(PART, part));
            }
        }
    }

    /** The parts only exist together. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (newState.is(this)) {
            return;
        }
        BlockPos main = findMain(state, pos);
        for (StandPart part : StandPart.values()) {
            BlockPos partPos = part.offsetFromMain(main, state.getValue(FACING));
            if (level.getBlockState(partPos) == state.setValue(PART, part)) {
                level.removeBlock(partPos, false);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hitResult) {
        if (!stack.is(ModItems.STOLEN_SACK)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            SettlementRequests.returnStolen(serverPlayer, findMain(state, pos), stack);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer) {
            SettlementRequests.openStand(serverPlayer, findMain(state, pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static BlockPos findMain(BlockState state, BlockPos pos) {
        return state.getValue(PART).findMain(pos, state.getValue(FACING));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE_NORTH_SOUTH : SHAPE_EAST_WEST;
    }
}
