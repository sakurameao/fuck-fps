package com.yuchao.blockcull.mixin;

import com.yuchao.blockcull.BlockCullConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * GGTU-style render resolution scaling: the main render target is created at a fraction of the
 * window resolution.  The vanilla blit then upscales that smaller frame to the window before
 * presenting, which is exactly what a "classic" (non-temporal) upscaler does.
 */
@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftResizeMixin {

    @ModifyArg(method = "m_5741_",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;m_83941_(IIZ)V"),
            index = 0, remap = false)
    private int blockcull$scaleWidth(int width) {
        return scaled(width);
    }

    @ModifyArg(method = "m_5741_",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;m_83941_(IIZ)V"),
            index = 1, remap = false)
    private int blockcull$scaleHeight(int height) {
        return scaled(height);
    }

    private static int scaled(int value) {
        double scale = BlockCullConfig.resolutionScale();
        if (scale >= 0.999D) {
            return value;
        }
        return Math.max(1, (int) Math.round(value * scale));
    }
}
