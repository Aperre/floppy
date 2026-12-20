package dev.aqpe.floppy;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class WaterSearchTest {
    private record Push(double x, double z) {}

    private static Push steer(double x, double y, double z, WaterSearch.Water water) {
        List<Push> pushes = new ArrayList<>();
        WaterSearch.steer(x, y, z, water, (dx, dz) -> pushes.add(new Push(dx, dz)));
        assertEquals(1, pushes.size());
        return pushes.get(0);
    }

    @Test
    void prefersNearestWaterAndBreaksTiesInOriginalScanOrder() {
        Push push = steer(0.5, 0.5, 0.5,
                (x, y, z) -> y == 0 && (x == -5 || x == -1 || z == 1));
        assertEquals(-0.005, push.x);
        assertEquals(0, push.z);
    }

    @Test
    void includesCornersAndNormalizesBeforeDroppingVerticalMovement() {
        Push push = steer(-0.5, 64.5, -0.5,
                (x, y, z) -> x == -6 && y == 66 && z == 4);
        assertEquals(-0.025 / Math.sqrt(54), push.x, 1e-12);
        assertEquals(0.025 / Math.sqrt(54), push.z, 1e-12);
    }

    @Test
    void aimsForBlockCenterFromExactFishPosition() {
        Push push = steer(0.75, 1.5, 0.5, (x, y, z) -> x == 1 && y == 1 && z == 1);
        assertEquals(0.003, push.x, 1e-12);
        assertEquals(0.004, push.z, 1e-12);
    }

    @Test
    void ignoresWaterOutsideTheSearchBox() {
        WaterSearch.steer(0.5, 0.5, 0.5,
                (x, y, z) -> Math.abs(x) > 5 || Math.abs(y) > 2 || Math.abs(z) > 5,
                (dx, dz) -> fail("Unexpected push"));
    }

    @Test
    void skipsZeroLengthDirectionAndStopsSearching() {
        WaterSearch.steer(0.5, 0.5, 0.5, (x, y, z) -> {
            assertEquals(0, x * x + y * y + z * z);
            return true;
        }, (dx, dz) -> fail("Fish is already at the water block's center"));
    }
}
