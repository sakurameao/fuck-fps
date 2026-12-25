package com.yuchao.blockcull;

import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import java.util.WeakHashMap;

/**
 * Precomputes, per BedrockPart, which cube faces are completely covered by an adjacent cube
 * of the same part.  Bit i corresponds to polygons[i] of BedrockCubeBox/BedrockCubePerFace:
 * 0 = EAST(+X), 1 = WEST(-X), 2 = DOWN(-Y), 3 = UP(+Y), 4 = NORTH(-Z), 5 = SOUTH(+Z).
 */
public final class BeCubeMask {

    private static final WeakHashMap<BedrockPart, Boolean> DONE = new WeakHashMap<>();
    private static final WeakHashMap<Object, Integer> MASKS = new WeakHashMap<>();
    private static final float EPS = 0.01f;

    private BeCubeMask() {
    }

    public static int maskOf(Object cube) {
        Integer mask = MASKS.get(cube);
        return mask == null ? 0 : mask;
    }

    public static void ensure(BedrockPart part) {
        if (part == null || DONE.put(part, Boolean.TRUE) != null) {
            return;
        }
        int n = part.cubes.size();
        if (n < 2) {
            return;
        }
        float[][] bounds = new float[n][];
        for (int i = 0; i < n; i++) {
            bounds[i] = boundsOf(part.cubes.get(i));
        }
        for (int i = 0; i < n; i++) {
            float[] a = bounds[i];
            if (a == null) {
                continue;
            }
            int mask = 0;
            for (int j = 0; j < n; j++) {
                if (i == j || bounds[j] == null) {
                    continue;
                }
                mask |= covered(a, bounds[j]);
            }
            if (mask != 0) {
                MASKS.put(part.cubes.get(i), mask);
            }
        }
    }

    private static float[] boundsOf(BedrockCube cube) {
        if (cube instanceof BedrockCubeBox box) {
            return new float[]{box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ};
        }
        if (cube instanceof BedrockCubePerFace perFace) {
            return new float[]{perFace.minX, perFace.minY, perFace.minZ, perFace.maxX, perFace.maxY, perFace.maxZ};
        }
        return null;
    }

    /** Which faces of a are completely covered by b (flush-plane test on the axis-aligned bounds). */
    private static int covered(float[] a, float[] b) {
        float ax0 = a[0], ay0 = a[1], az0 = a[2], ax1 = a[3], ay1 = a[4], az1 = a[5];
        float bx0 = b[0], by0 = b[1], bz0 = b[2], bx1 = b[3], by1 = b[4], bz1 = b[5];
        int mask = 0;
        if (Math.abs(bx0 - ax1) < EPS && by0 <= ay0 + EPS && by1 >= ay1 - EPS && bz0 <= az0 + EPS && bz1 >= az1 - EPS) {
            mask |= 1 << 0; // EAST
        }
        if (Math.abs(bx1 - ax0) < EPS && by0 <= ay0 + EPS && by1 >= ay1 - EPS && bz0 <= az0 + EPS && bz1 >= az1 - EPS) {
            mask |= 1 << 1; // WEST
        }
        if (Math.abs(by1 - ay0) < EPS && bx0 <= ax0 + EPS && bx1 >= ax1 - EPS && bz0 <= az0 + EPS && bz1 >= az1 - EPS) {
            mask |= 1 << 2; // DOWN (neighbor above)
        }
        if (Math.abs(by0 - ay1) < EPS && bx0 <= ax0 + EPS && bx1 >= ax1 - EPS && bz0 <= az0 + EPS && bz1 >= az1 - EPS) {
            mask |= 1 << 3; // UP (neighbor below)
        }
        if (Math.abs(bz1 - az0) < EPS && bx0 <= ax0 + EPS && bx1 >= ax1 - EPS && by0 <= ay0 + EPS && by1 >= ay1 - EPS) {
            mask |= 1 << 4; // NORTH
        }
        if (Math.abs(bz0 - az1) < EPS && bx0 <= ax0 + EPS && bx1 >= ax1 - EPS && by0 <= ay0 + EPS && by1 >= ay1 - EPS) {
            mask |= 1 << 5; // SOUTH
        }
        return mask;
    }
}
