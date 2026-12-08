package dev.sfmwirelessextend.antenna;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

class AntennaShapesTest {
    private static final double EPS = 1e-9;

    private static void assertBox(AABB box, double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] want = {x0, y0, z0, x1, y1, z1};
        double[] got = {box.minX * 16, box.minY * 16, box.minZ * 16, box.maxX * 16, box.maxY * 16, box.maxZ * 16};
        for (int i = 0; i < 6; i++) {
            assertEquals(want[i], got[i], EPS, "coordinate " + i + " of " + box);
        }
    }

    @Test
    void uprightBaseSitsOnTheFloor() {
        assertBox(AntennaShapes.along(Direction.UP, 2, 0, 6).bounds(), 2, 0, 2, 14, 6, 14);
    }

    @Test
    void hangingBaseSitsOnTheCeiling() {
        assertBox(AntennaShapes.along(Direction.DOWN, 2, 0, 6).bounds(), 2, 10, 2, 14, 16, 14);
    }

    @Test
    void northFacingBaseSitsOnTheSouthWall() {
        // clicked the north face of a block to the south: base against z = 16, mast toward z = 0
        assertBox(AntennaShapes.along(Direction.NORTH, 2, 0, 6).bounds(), 2, 2, 10, 14, 14, 16);
        assertBox(AntennaShapes.along(Direction.NORTH, 6, 6, 16).bounds(), 6, 6, 0, 10, 10, 10);
    }

    @Test
    void eastFacingBaseSitsOnTheWestWall() {
        assertBox(AntennaShapes.along(Direction.EAST, 2, 0, 6).bounds(), 0, 2, 2, 6, 14, 14);
    }

    @Test
    void everyFacingHasAShapeWithinTheBlock() {
        for (Direction d : Direction.values()) {
            AABB b = AntennaShapes.forFacing(d).bounds();
            assertEquals(0, Math.min(Math.min(b.minX, b.minY), b.minZ) * 16 % 1, EPS);
            assertEquals(true, b.maxX <= 1 && b.maxY <= 1 && b.maxZ <= 1 && b.minX >= 0 && b.minY >= 0 && b.minZ >= 0, d.toString());
        }
    }
}
