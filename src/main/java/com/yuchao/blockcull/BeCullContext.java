package com.yuchao.blockcull;

import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** Per-thread "we are inside a block entity render" flag plus occlusion cache. */
public final class BeCullContext {

    private static final ThreadLocal<int[]> DEPTH = ThreadLocal.withInitial(() -> new int[1]);
    private static final long TTL_NANOS = 200_000_000L;
    private static final WeakHashMap<BlockEntity, Cache> CACHE = new WeakHashMap<>();

    private BeCullContext() {
    }

    private static final class Cache {
        long expire;
        Vec3 camera;
        boolean occluded;
    }

    public static void enter() {
        DEPTH.get()[0]++;
    }

    public static void exit() {
        int[] d = DEPTH.get();
        if (d[0] > 0) {
            d[0]--;
        }
    }

    public static boolean active() {
        return DEPTH.get()[0] > 0;
    }

    /** True when the camera is a TaCZ decor block entity (namespace tacz). */
    public static boolean isDecor(BlockEntity be) {
        try {
            ResourceLocation key = ForgeRegistries.BLOCKS.getKey(be.m_58900_().m_60734_());
            return key != null && "tacz".equals(key.m_135827_());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean occluded(BlockEntity be, Vec3 camera, Vec3 target) {
        long now = System.nanoTime();
        Cache entry = CACHE.get(be);
        if (entry != null && now < entry.expire && entry.camera != null
                && entry.camera.m_82554_(camera) < 16.0) {
            return entry.occluded;
        }
        boolean occluded = false;
        try {
            Minecraft mc = Minecraft.m_91087_();
            ClientLevel level = mc.f_91073_;
            if (level != null && mc.f_91074_ != null) {
                Vec3 delta = target.m_82546_(camera);
                double len = Math.sqrt(delta.m_82554_(Vec3.f_82478_));
                if (len > 0.6) {
                    Vec3 to = camera.m_82549_(delta.m_82490_((len - 0.35) / len));
                    BlockHitResult hit = level.m_45547_(new ClipContext(camera, to,
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.f_91074_));
                    occluded = hit.m_6662_() != HitResult.Type.MISS;
                }
            }
        } catch (Throwable ignored) {
        }
        if (entry == null) {
            entry = new Cache();
            CACHE.put(be, entry);
        }
        entry.expire = now + TTL_NANOS;
        entry.camera = camera;
        entry.occluded = occluded;
        return occluded;
    }

    public static Vec3 center(BlockEntity be) {
        BlockPos pos = be.m_58899_();
        return new Vec3(pos.m_123341_() + 0.5D, pos.m_123342_() + 0.5D, pos.m_123343_() + 0.5D);
    }
}
