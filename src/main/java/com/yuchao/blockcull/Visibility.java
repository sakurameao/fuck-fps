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
 * Conservative visibility helper.  For each face of the bounding box that points toward the
 * camera (at most 3 faces: one per axis), a ray is cast from the camera to that face's center.
 * The object is occluded only when every camera-facing face is blocked by an opaque
 * (light-blocking) block.  Transparent / partial blocks never count as occluders.
 */
public final class Visibility {

    private Visibility() {
    }

    /** True when at least one camera-facing face of the box has a clear line of sight. */
    public static boolean anyPointVisible(Vec3 camera, Entity viewer, BlockGetter level, AABB box) {
        double cx = camera.f_82479_;
        double cy = camera.f_82480_;
        double cz = camera.f_82481_;
        double midX = (box.f_82288_ + box.f_82291_) * 0.5D;
        double midY = (box.f_82289_ + box.f_82292_) * 0.5D;
        double midZ = (box.f_82290_ + box.f_82293_) * 0.5D;

        boolean tested = false;
        // face perpendicular to X that the camera looks at
        if (cx < box.f_82288_) {
            tested = true;
            if (rayVisible(camera, new Vec3(box.f_82288_, midY, midZ), viewer, level)) {
                return true;
            }
        } else if (cx > box.f_82291_) {
            tested = true;
            if (rayVisible(camera, new Vec3(box.f_82291_, midY, midZ), viewer, level)) {
                return true;
            }
        }
        // face perpendicular to Y
        if (cy < box.f_82289_) {
            tested = true;
            if (rayVisible(camera, new Vec3(midX, box.f_82289_, midZ), viewer, level)) {
                return true;
            }
        } else if (cy > box.f_82292_) {
            tested = true;
            if (rayVisible(camera, new Vec3(midX, box.f_82292_, midZ), viewer, level)) {
                return true;
            }
        }
        // face perpendicular to Z
        if (cz < box.f_82290_) {
            tested = true;
            if (rayVisible(camera, new Vec3(midX, midY, box.f_82290_), viewer, level)) {
                return true;
            }
        } else if (cz > box.f_82293_) {
            tested = true;
            if (rayVisible(camera, new Vec3(midX, midY, box.f_82293_), viewer, level)) {
                return true;
            }
        }
        // camera inside the box, or no facing face: never cull
        return !tested;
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
