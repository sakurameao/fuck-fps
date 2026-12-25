package com.yuchao.blockcull.mixin;

import com.yuchao.blockcull.BlockCullConfig;
import com.yuchao.blockcull.EntityOcclusion;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides entities whose eye position is blocked by solid blocks from the camera. */
@Mixin(value = EntityRenderDispatcher.class, remap = false)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "m_114397_", at = @At("HEAD"), cancellable = true, remap = false)
    private <E extends Entity> void blockcull$cullEntity(E entity, Frustum frustum, double camX, double camY,
                                                         double camZ, CallbackInfoReturnable<Boolean> cir) {
        if (!BlockCullConfig.cullOccludedEntities() || entity == null) {
            return;
        }
        // With Iris/Oculus the same entity render runs in the shadow pass from the light's
        // camera; our main-camera ray test would remove shadow casters there.  The main
        // pass still uses the real camera, so culling stays enabled outside the shadow pass.
        if (com.yuchao.blockcull.ShaderState.shaderPackActive() && com.yuchao.blockcull.ShaderState.shadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer self = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (self == null || level == null || entity == self) {
            return;
        }
        if (self.m_20202_() == entity) {
            return;
        }
        Camera camera = mc.f_91063_.m_109153_();
        Vec3 cameraPos = camera.m_90583_();
        if (EntityOcclusion.occluded(entity, cameraPos, self, level)) {
            cir.setReturnValue(false);
        }
    }
}
