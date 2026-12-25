package com.yuchao.blockcull;

import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Solid-block line-of-sight test for entities, cached per entity for 200 ms. */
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
            Vec3 target = entity.m_20299_(1.0f);
            if (target.m_82554_(camera) > 1.0) {
                Vec3 delta = target.m_82546_(camera);
                double len = Math.sqrt(delta.m_82554_(Vec3.f_82478_));
                Vec3 to = camera.m_82549_(delta.m_82490_((len - 0.25) / len));
                BlockHitResult hit = level.m_45547_(new ClipContext(camera, to,
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer));
                occluded = hit.m_6662_() != HitResult.Type.MISS;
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
