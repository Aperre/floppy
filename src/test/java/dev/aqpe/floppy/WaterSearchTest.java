package dev.aqpe.floppy;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class WaterSearchTest {
    private record Velocity(double x, double z) {}

    private static Velocity steer(double x, double y, double z, WaterSearch.Water water) {
        List<Velocity> velocities = new ArrayList<>();
        WaterSearch.steer(x, y, z, water, (dx, dz) -> velocities.add(new Velocity(dx, dz)));
        assertEquals(1, velocities.size());
        return velocities.get(0);
    }

    @Test
    void prefersNearestWaterAndBreaksTiesInOriginalScanOrder() {
        Velocity velocity = steer(0.5, 0.5, 0.5,
                (x, y, z) -> y == 0 && (x == -5 || x == -1 || z == 1));
        assertEquals(-0.16, velocity.x);
        assertEquals(0, velocity.z);
    }

    @Test
    void reachesDiagonalCornersAtFullHorizontalSpeedEvenWithAHeightDifference() {
        Velocity velocity = steer(-0.5, 64.5, -0.5,
                (x, y, z) -> x == -6 && y == 66 && z == 4);
        assertEquals(-0.16 / Math.sqrt(2), velocity.x, 1e-12);
        assertEquals(0.16 / Math.sqrt(2), velocity.z, 1e-12);
    }

    @Test
    void aimsForBlockCenterFromExactFishPosition() {
        Velocity velocity = steer(0.75, 1.5, 0.5, (x, y, z) -> x == 1 && y == 1 && z == 1);
        assertEquals(0.096, velocity.x, 1e-12);
        assertEquals(0.128, velocity.z, 1e-12);
    }

    @Test
    void shortensTheLastHopToAvoidOvershootingANarrowPool() {
        Velocity velocity = steer(0.9, 64, 0.5, (x, y, z) -> x == 1 && y == 63 && z == 0);
        assertEquals(0.1, velocity.x, 1e-12);
        assertEquals(0, velocity.z);
    }

    @Test
    void ignoresWaterOutsideTheSearchBox() {
        WaterSearch.steer(0.5, 0.5, 0.5,
                (x, y, z) -> Math.abs(x) > 5 || Math.abs(y) > 2 || Math.abs(z) > 5,
                (dx, dz) -> fail("Unexpected velocity"));
    }

    @Test
    void skipsZeroLengthDirectionAndStopsSearching() {
        WaterSearch.steer(0.5, 0.5, 0.5, (x, y, z) -> {
            assertEquals(0, x * x + y * y + z * z);
            return true;
        }, (dx, dz) -> fail("Fish is already at the water block's center"));
    }
}
