package dev.sfmwirelessextend.antenna;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class WirelessReachRangeTest {
    private static final BlockPos CENTER = new BlockPos(100, 64, -100);

    @Test
    void edgeOfCubeIsInside() {
        assertTrue(WirelessReach.withinCube(CENTER, CENTER.offset(16, -16, 16), 16));
    }

    @Test
    void oneStepPastAnyAxisIsOutside() {
        assertFalse(WirelessReach.withinCube(CENTER, CENTER.offset(17, 0, 0), 16));
        assertFalse(WirelessReach.withinCube(CENTER, CENTER.offset(0, -17, 0), 16));
        assertFalse(WirelessReach.withinCube(CENTER, CENTER.offset(0, 0, 17), 16));
    }

    @Test
    void cornerUsesPerAxisDistanceNotEuclidean() {
        assertTrue(WirelessReach.withinCube(CENTER, CENTER.offset(16, 16, 16), 16));
    }

    @Test
    void extremeCoordinatesDoNotOverflow() {
        BlockPos far = new BlockPos(30_000_000, 64, -30_000_000);
        assertFalse(WirelessReach.withinCube(new BlockPos(-30_000_000, 64, 30_000_000), far, 512));
    }
}
