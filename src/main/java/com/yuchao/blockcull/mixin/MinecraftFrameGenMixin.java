package com.yuchao.blockcull.mixin;

import com.mojang.blaze3d.platform.Window;
import com.yuchao.blockcull.FrameBlend;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Frame generation hook: runs right before the window swap, when the back buffer holds the
 * finished frame B and the default framebuffer is bound.  Frame blending is done entirely at
 * the presentation layer so it coexists with Oculus/Iris shaders and TaCZ.
 */
@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftFrameGenMixin {

    @Shadow
    private volatile boolean f_91012_;

    @Shadow
    private Window f_90990_;

    @Inject(method = "m_91383_",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;m_85435_()V", shift = At.Shift.BEFORE, ordinal = 0),
            remap = false)
    private void blockcull$frameGen(boolean renderLevel, CallbackInfo ci) {
        if (!renderLevel) {
            return;
        }
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.f_91073_ == null || mc.f_91080_ != null || this.f_91012_) {
            return;
        }
        FrameBlend.beforeSwap(mc, this.f_90990_);
    }
}
