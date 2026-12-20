package dev.aqpe.floppy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class WaterSearch {
    private static final List<Offset> OFFSETS = offsets();

    @FunctionalInterface
    public interface Water {
        boolean at(int x, int y, int z);
    }

    @FunctionalInterface
    public interface Push {
        void add(double x, double z);
    }

    private record Offset(int x, int y, int z) {
        int distanceSquared() {
            return x * x + y * y + z * z;
        }
    }

    private static List<Offset> offsets() {
        List<Offset> offsets = new ArrayList<>();
        for (int x = -5; x <= 5; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -5; z <= 5; z++) {
                    offsets.add(new Offset(x, y, z));
                }
            }
        }
        // Stable sorting preserves the original x/y/z tie-break and lets us
        // stop as soon as we find the closest water block.
        offsets.sort(Comparator.comparingInt(Offset::distanceSquared));
        return List.copyOf(offsets);
    }

    public static void steer(double x, double y, double z, Water water, Push push) {
        int blockX = (int) Math.floor(x);
        int blockY = (int) Math.floor(y);
        int blockZ = (int) Math.floor(z);
        for (Offset offset : OFFSETS) {
            int wx = blockX + offset.x;
            int wy = blockY + offset.y;
            int wz = blockZ + offset.z;
            if (!water.at(wx, wy, wz)) continue;

            // Normalize in 3D before dropping Y, just like the vanilla Vec3 calculation.
            double dx = wx + 0.5 - x;
            double dy = wy + 0.5 - y;
            double dz = wz + 0.5 - z;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length >= 1.0e-4 && (dx != 0 || dz != 0)) {
                push.add(0.005 * dx / length, 0.005 * dz / length);
            }
            return;
        }
    }

    private WaterSearch() {}
}
