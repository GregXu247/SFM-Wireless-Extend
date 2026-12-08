package dev.sfmwirelessextend.antenna;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Outline/collision shapes of the antenna, rotated so the base sits opposite its facing. */
final class AntennaShapes {
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.values()) {
            SHAPES.put(facing, Shapes.or(
                    along(facing, 2, 0, 6),     // framed base, 12 x 12
                    along(facing, 6, 6, 16)));  // collar, mast and tip
        }
    }

    private AntennaShapes() {
    }

    static VoxelShape forFacing(Direction facing) {
        return SHAPES.get(facing);
    }

    /**
     * A square box centred on the facing axis, {@code inset} pixels in from the block edges across
     * the axis, spanning {@code from}..{@code to} pixels along it measured from the base.
     */
    static VoxelShape along(Direction facing, double inset, double from, double to) {
        double lo = inset / 16, hi = (16 - inset) / 16;
        boolean positive = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        double a = (positive ? from : 16 - to) / 16;
        double b = (positive ? to : 16 - from) / 16;
        return switch (facing.getAxis()) {
            case X -> Shapes.box(a, lo, lo, b, hi, hi);
            case Y -> Shapes.box(lo, a, lo, hi, b, hi);
            case Z -> Shapes.box(lo, lo, a, hi, hi, b);
        };
    }
}
