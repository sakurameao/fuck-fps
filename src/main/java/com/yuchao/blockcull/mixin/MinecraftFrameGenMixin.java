package com.yuchao.blockcull.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.yuchao.blockcull.BlockCullConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Simple frame generation: after a normal frame has been presented, render one extra frame
 * with the partial tick halfway between the previous and current frame, blit it and present it.
 * This doubles the GPU cost per loop (real frame rate halves on GPU-bound systems) - it only
 * inserts an interpolated display frame between two real ones.
 */
@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftFrameGenMixin {

    @Shadow
    public GameRenderer f_91063_;

    @Shadow
    private RenderTarget f_91042_;

    @Shadow
    private Window f_90990_;

    @Shadow
    private Timer f_90991_;

    @Shadow
    private volatile boolean f_91012_;

    @Shadow
    private float f_91013_;

    @Unique
    private static float blockcull$lastPartial = -1.0f;

    @Inject(method = "m_91383_",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;m_85435_()V", shift = At.Shift.AFTER, ordinal = 0),
            remap = false)
    private void blockcull$insertInterpolatedFrame(boolean renderLevel, CallbackInfo ci) {
        if (!BlockCullConfig.frameInterpolation() || !renderLevel) {
            return;
        }
        // Double-rendering while a shader pack drives the pipeline breaks its state; stay off.
        if (com.yuchao.blockcull.ShaderState.shaderPackActive()) {
            return;
        }
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.f_91073_ == null || mc.f_91080_ != null || this.f_91012_) {
            return;
        }
        if (f_90990_.m_85441_() <= 0 || f_90990_.m_85442_() <= 0) {
            return;
        }
        float current = f_90991_.f_92518_;
        float last = blockcull$lastPartial;
        blockcull$lastPartial = current;
        if (last < 0.0f) {
            return;
        }
        float mid = current >= last ? last + (current - last) * 0.5f : current * 0.5f;
        try {
            f_91063_.m_109093_(mid, System.nanoTime(), true);
            f_91042_.m_83970_();
            f_91042_.m_83938_(f_90990_.m_85441_(), f_90990_.m_85442_());
            f_90990_.m_85435_();
        } catch (Throwable ignored) {
        }
    }
}
