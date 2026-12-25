package com.yuchao.blockcull.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yuchao.blockcull.BeCullContext;
import com.yuchao.blockcull.BeLod;
import com.yuchao.blockcull.BlockCullConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Block entity rendering gate: distance limit, solid-block occlusion test, and far billboard
 * LOD for TaCZ decor blocks.  A per-thread flag is raised for the duration of the original
 * render so the cube mixins can apply the hidden-face mask only inside block entity renders.
 */
@Mixin(value = BlockEntityRenderDispatcher.class, remap = false)
public abstract class BlockEntityRenderDispatcherMixin {

    @Inject(method = "m_112267_", at = @At("HEAD"), cancellable = true, remap = false)
    private void blockcull$head(BlockEntity blockEntity, float partialTick, PoseStack poseStack,
                                MultiBufferSource bufferSource, CallbackInfo ci) {
        if (blockEntity != null) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91073_ != null && mc.f_91074_ != null) {
                Vec3 camera = mc.f_91063_.m_109153_().m_90583_();
                Vec3 center = BeCullContext.center(blockEntity);
                double distanceSqr = center.m_82554_(camera);
                // The shadow pass renders block entities from the light camera; main-camera
                // occlusion and the billboard LOD must not run there.  Main pass keeps them.
                if (!(com.yuchao.blockcull.ShaderState.shaderPackActive() && com.yuchao.blockcull.ShaderState.shadowPass())) {
                    if (BlockCullConfig.cullOccludedBlockEntities()) {
                        double max = BlockCullConfig.maxBlockEntityDistance();
                        if (distanceSqr > max * max) {
                            ci.cancel();
                            return;
                        }
                        if (BeCullContext.occluded(blockEntity, camera, center)) {
                            ci.cancel();
                            return;
                        }
                    }
                    if (BlockCullConfig.lodBillboard() && BeCullContext.isDecor(blockEntity)) {
                        double lod = BlockCullConfig.lodDistance();
                        if (distanceSqr > lod * lod && BeLod.render(blockEntity, poseStack, bufferSource)) {
                            ci.cancel();
                            return;
                        }
                    }
                }
            }
        }
        BeCullContext.enter();
    }

    @Inject(method = "m_112267_", at = @At("RETURN"), remap = false)
    private void blockcull$return(BlockEntity blockEntity, float partialTick, PoseStack poseStack,
                                  MultiBufferSource bufferSource, CallbackInfo ci) {
        BeCullContext.exit();
    }
}
