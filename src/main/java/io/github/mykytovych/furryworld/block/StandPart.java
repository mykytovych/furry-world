package io.github.mykytovych.furryworld.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/** One of the six blocks of a settlement stand. Left and right are as seen from behind the stand. */
public enum StandPart implements StringRepresentable {
    LOWER_LEFT("lower_left", -1, 0),
    LOWER("lower", 0, 0),
    LOWER_RIGHT("lower_right", 1, 0),
    UPPER_LEFT("upper_left", -1, 1),
    UPPER("upper", 0, 1),
    UPPER_RIGHT("upper_right", 1, 1);

    /** The part whose position stands for the whole settlement. */
    public static final StandPart MAIN = LOWER;

    private final String name;
    private final int column;
    private final int row;

    StandPart(String name, int column, int row) {
        this.name = name;
        this.column = column;
        this.row = row;
    }

    /** Returns the position of this part of the stand that has its main part at the given position. */
    public BlockPos offsetFromMain(BlockPos main, Direction facing) {
        return main.relative(facing.getClockWise(), column).above(row);
    }

    /** Returns the position of the main part of the stand that has this part at the given position. */
    public BlockPos findMain(BlockPos pos, Direction facing) {
        return pos.relative(facing.getClockWise(), -column).below(row);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
