package com.yuchao.blockcull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Conservative visibility helper: an object is reported occluded only when every sample point
 * of its bounding box is blocked by an opaque (light-blocking) block from the camera.
 * Transparent / non-full blocks (glass, water, leaves, ...) never count as occluders.
 */
public final class Visibility {

    private static final double[][] CORNERS = {
            {0, 0, 0}, {1, 0, 0}, {0, 1, 0}, {1, 1, 0},
            {0, 0, 1}, {1, 0, 1}, {0, 1, 1}, {1, 1, 1},
            {0.5, 0.5, 0.5}, {0.5, 0, 0.5}, {0.5, 1, 0.5},
            {0.5, 0.5, 0}, {0.5, 0.5, 1}, {0, 0.5, 0.5}, {1, 0.5, 0.5}
    };

    private Visibility() {
    }

    /** True when any sampled point of the box has a clear line of sight from the camera. */
    public static boolean anyPointVisible(Vec3 camera, Entity viewer, BlockGetter level, AABB box) {
        for (double[] c : CORNERS) {
            Vec3 p = new Vec3(
                    box.f_82288_ + (box.f_82291_ - box.f_82288_) * c[0],
                    box.f_82289_ + (box.f_82292_ - box.f_82289_) * c[1],
                    box.f_82290_ + (box.f_82293_ - box.f_82290_) * c[2]);
            if (rayVisible(camera, p, viewer, level)) {
                return true;
            }
        }
        return false;
    }

    /** Walks the ray and only lets truly opaque blocks stop it. */
    private static boolean rayVisible(Vec3 camera, Vec3 point, Entity viewer, BlockGetter level) {
        Vec3 from = camera;
        for (int step = 0; step < 8; step++) {
            Vec3 delta = point.m_82546_(from);
            double len2 = delta.m_82554_(Vec3.f_82478_);
            if (len2 < 0.09D) {
                return true;
            }
            double len = Math.sqrt(len2);
            Vec3 to = from.m_82549_(delta.m_82490_((len - 0.05D) / len));
            BlockHitResult hit = (BlockHitResult) level.m_45547_(new ClipContext(from, to,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, viewer));
            if (hit.m_6662_() == HitResult.Type.MISS) {
                return true;
            }
            BlockPos pos = hit.m_82425_();
            BlockState state = level.m_8055_(pos);
            if (state.m_60739_(level, pos) >= 15) {
                return false;
            }
            // transparent or partial block: continue the ray just past it
            Vec3 direction = delta.m_82490_(1.0D / len);
            from = hit.m_82450_().m_82549_(direction.m_82490_(0.25D));
            if (from.m_82554_(to) < 0.01D) {
                return true;
            }
        }
        return true;
    }
}
