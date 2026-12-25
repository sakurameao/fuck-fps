package com.yuchao.blockcull;

import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Conservative solid-block visibility test for entities.  The result is cached for at most
 * 100 ms and only while both the camera and the entity bounding box have barely moved.
 */
public final class EntityOcclusion {

    private static final long TTL_NANOS = 100_000_000L;
    private static final double CAMERA_MOVE_SQR = 0.25D;
    private static final double ENTITY_MOVE_SQR = 0.01D;
    private static final WeakHashMap<Entity, Cache> CACHE = new WeakHashMap<>();

    private EntityOcclusion() {
    }

    private static final class Cache {
        long expire;
        Vec3 camera;
        Vec3 center;
        boolean occluded;
    }

    public static boolean occluded(Entity entity, Vec3 camera, Entity viewer, BlockGetter level) {
        AABB box = entity.m_20191_();
        if (box == null) {
            return false;
        }
        Vec3 center = box.m_82399_();
        long now = System.nanoTime();
        Cache entry = CACHE.get(entity);
        if (entry != null && now < entry.expire && entry.camera != null && entry.center != null
                && entry.camera.m_82554_(camera) < CAMERA_MOVE_SQR
                && entry.center.m_82554_(center) < ENTITY_MOVE_SQR) {
            return entry.occluded;
        }
        boolean occluded = false;
        try {
            if (center.m_82554_(camera) > 1.0D) {
                // Cull only when the whole bounding box is blocked; any visible point keeps it.
                occluded = !Visibility.anyPointVisible(camera, viewer, level, box);
            }
        } catch (Throwable ignored) {
        }
        if (entry == null) {
            entry = new Cache();
            CACHE.put(entity, entry);
        }
        entry.expire = now + TTL_NANOS;
        entry.camera = camera;
        entry.center = center;
        entry.occluded = occluded;
        return occluded;
    }
}
