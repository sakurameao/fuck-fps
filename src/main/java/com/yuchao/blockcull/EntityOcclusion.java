package com.yuchao.blockcull;

import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Conservative solid-block visibility test for entities, cached per entity for 200 ms. */
public final class EntityOcclusion {

    private static final long TTL_NANOS = 200_000_000L;
    private static final WeakHashMap<Entity, Cache> CACHE = new WeakHashMap<>();

    private EntityOcclusion() {
    }

    private static final class Cache {
        long expire;
        Vec3 camera;
        boolean occluded;
    }

    public static boolean occluded(Entity entity, Vec3 camera, Entity viewer, BlockGetter level) {
        long now = System.nanoTime();
        Cache entry = CACHE.get(entity);
        if (entry != null && now < entry.expire && entry.camera != null
                && entry.camera.m_82554_(camera) < 16.0) {
            return entry.occluded;
        }
        boolean occluded = false;
        try {
            AABB box = entity.m_20191_();
            if (box != null && box.m_82399_().m_82554_(camera) > 1.0) {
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
        entry.occluded = occluded;
        return occluded;
    }
}
