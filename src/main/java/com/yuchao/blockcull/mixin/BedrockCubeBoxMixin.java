package com.yuchao.blockcull.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.yuchao.blockcull.BeCubeEmit;
import com.yuchao.blockcull.BeCubeMask;
import com.yuchao.blockcull.BeCullContext;
import com.yuchao.blockcull.BlockCullConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Inside a block entity render, skip cube faces covered by an adjacent cube of the same bone. */
@Mixin(value = BedrockCubeBox.class, priority = 2000, remap = false)
public abstract class BedrockCubeBoxMixin {

    @Shadow
    @Final
    private BedrockPolygon[] polygons;

    @Inject(method = "compile", at = @At("HEAD"), cancellable = true, remap = false)
    private void blockcull$compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay,
                                   float red, float green, float blue, float alpha, CallbackInfo ci) {
        if (!BeCullContext.active() || !BlockCullConfig.cubeFaceCulling()) {
            return;
        }
        int mask = BeCubeMask.maskOf(this);
        BeCubeEmit.emit(pose, consumer, this.polygons, mask, light, overlay, red, green, blue, alpha);
        ci.cancel();
    }
}
