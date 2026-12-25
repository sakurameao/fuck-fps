package com.yuchao.blockcull.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.yuchao.blockcull.BeCubeMask;
import com.yuchao.blockcull.BeCullContext;
import com.yuchao.blockcull.BlockCullConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Builds the hidden-face mask of a bone lazily when it is drawn inside a block entity. */
@Mixin(value = BedrockPart.class, remap = false)
public abstract class BedrockPartMixin {

    @Inject(method = "compile", at = @At("HEAD"), remap = false)
    private void blockcull$prepare(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay,
                                   float red, float green, float blue, float alpha, CallbackInfo ci) {
        if (BeCullContext.active() && BlockCullConfig.cubeFaceCulling()) {
            BeCubeMask.ensure((BedrockPart) (Object) this);
        }
    }
}
