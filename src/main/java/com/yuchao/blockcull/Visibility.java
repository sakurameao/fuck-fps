package com.yuchao.blockcull;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Conservative visibility helper: an object is reported occluded only when every sample point
 * of its bounding box is blocked by a solid block from the camera.  As soon as one point has a
 * clear line of sight the object stays visible.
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
            Vec3 delta = p.m_82546_(camera);
            double len2 = delta.m_82554_(Vec3.f_82478_);
            if (len2 < 0.09) {
                return true;
            }
            double len = Math.sqrt(len2);
            Vec3 to = camera.m_82549_(delta.m_82490_((len - 0.05) / len));
            if (level.m_45547_(new ClipContext(camera, to, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, viewer)).m_6662_() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }
}
