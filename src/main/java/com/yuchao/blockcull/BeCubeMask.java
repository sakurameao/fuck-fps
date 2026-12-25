package com.yuchao.blockcull;

import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.tacz.guns.client.model.bedrock.BedrockVertex;
import java.lang.reflect.Field;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Precomputes, per BedrockPart, which cube faces are completely hidden by another cube of the
 * same part.  Coverage is checked on the actual face polygons (including cube inflation), and a
 * face is only dropped when one single neighbouring face is coplanar, opposite-facing and fully
 * covers it - i.e. the face can never be seen.
 */
public final class BeCubeMask {

    private static final WeakHashMap<BedrockPart, Boolean> DONE = new WeakHashMap<>();
    private static final WeakHashMap<Object, Integer> MASKS = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> POLYGON_FIELDS = new ConcurrentHashMap<>();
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
        Face[][] faces = new Face[n][];
        for (int i = 0; i < n; i++) {
            faces[i] = faceOf(part.cubes.get(i));
        }
        for (int i = 0; i < n; i++) {
            if (faces[i] == null) {
                continue;
            }
            int mask = 0;
            for (int fi = 0; fi < faces[i].length; fi++) {
                Face a = faces[i][fi];
                if (a == null) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (i == j || faces[j] == null) {
                        continue;
                    }
                    boolean covered = false;
                    for (Face b : faces[j]) {
                        if (b != null && covers(a, b)) {
                            covered = true;
                            break;
                        }
                    }
                    if (covered) {
                        mask |= 1 << fi;
                        break;
                    }
                }
            }
            if (mask != 0) {
                MASKS.put(part.cubes.get(i), mask);
            }
        }
    }

    private static Face[] faceOf(BedrockCube cube) {
        BedrockPolygon[] polygons = polygonsOf(cube);
        if (polygons == null) {
            return null;
        }
        Face[] faces = new Face[polygons.length];
        for (int i = 0; i < polygons.length; i++) {
            BedrockPolygon p = polygons[i];
            if (p == null || p.vertices == null || p.vertices.length < 3) {
                continue;
            }
            int axis = 0;
            float sign = 1.0f;
            if (p.normal != null) {
                float ax = Math.abs(p.normal.x);
                float ay = Math.abs(p.normal.y);
                float az = Math.abs(p.normal.z);
                if (ay >= ax && ay >= az) {
                    axis = 1;
                    sign = Math.signum(p.normal.y);
                } else if (az >= ax) {
                    axis = 2;
                    sign = Math.signum(p.normal.z);
                } else {
                    axis = 0;
                    sign = Math.signum(p.normal.x);
                }
                if (sign == 0.0f) {
                    sign = 1.0f;
                }
            }
            Vector3 first = pos(p.vertices[0]);
            float plane = axis == 0 ? first.x : axis == 1 ? first.y : first.z;
            float minU = Float.MAX_VALUE, minV = Float.MAX_VALUE;
            float maxU = -Float.MAX_VALUE, maxV = -Float.MAX_VALUE;
            for (BedrockVertex v : p.vertices) {
                Vector3 q = pos(v);
                float u = axis == 0 ? q.y : q.x;
                float w = axis == 2 ? q.y : q.z;
                minU = Math.min(minU, u);
                minV = Math.min(minV, w);
                maxU = Math.max(maxU, u);
                maxV = Math.max(maxV, w);
            }
            faces[i] = new Face(axis, sign, plane, minU, minV, maxU, maxV);
        }
        return faces;
    }

    /** True when b is the opposite face on the same plane and fully covers a. */
    private static boolean covers(Face a, Face b) {
        if (a.axis != b.axis || a.sign * b.sign >= 0.0f) {
            return false;
        }
        if (Math.abs(a.plane - b.plane) > EPS) {
            return false;
        }
        return b.minU <= a.minU + EPS && b.maxU >= a.maxU - EPS
                && b.minV <= a.minV + EPS && b.maxV >= a.maxV - EPS;
    }

    private static BedrockPolygon[] polygonsOf(BedrockCube cube) {
        try {
            Field f = POLYGON_FIELDS.computeIfAbsent(cube.getClass(), cls -> {
                try {
                    Field field = cls.getDeclaredField("polygons");
                    field.setAccessible(true);
                    return field;
                } catch (Throwable t) {
                    return null;
                }
            });
            if (f == null) {
                return null;
            }
            Object value = f.get(cube);
            return value instanceof BedrockPolygon[] ? (BedrockPolygon[]) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Vector3 pos(BedrockVertex v) {
        return new Vector3(v.pos.x(), v.pos.y(), v.pos.z());
    }

    private static final class Vector3 {
        final float x, y, z;

        Vector3(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class Face {
        final int axis;
        final float sign;
        final float plane;
        final float minU, minV, maxU, maxV;

        Face(int axis, float sign, float plane, float minU, float minV, float maxU, float maxV) {
            this.axis = axis;
            this.sign = sign;
            this.plane = plane;
            this.minU = minU;
            this.minV = minV;
            this.maxU = maxU;
            this.maxV = maxV;
        }
    }
}
