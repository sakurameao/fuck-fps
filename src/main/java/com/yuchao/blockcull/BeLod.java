package com.yuchao.blockcull;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * Far-distance LOD: a camera-facing quad textured with the block's particle sprite, drawn with
 * the block's light.  Only one quad is submitted instead of the whole Bedrock model.
 */
public final class BeLod {

    private static final ResourceLocation ATLAS = new ResourceLocation("textures/atlas/blocks.png");

    private BeLod() {
    }

    public static boolean render(BlockEntity be, PoseStack poseStack, MultiBufferSource buffers) {
        Level level = be.m_58904_();
        if (level == null) {
            return false;
        }
        try {
            BlockState state = be.m_58900_();
            Minecraft mc = Minecraft.m_91087_();
            TextureAtlasSprite sprite = mc.m_91289_().m_110907_().m_110882_(state);
            if (sprite == null) {
                return false;
            }
            Matrix4f top = poseStack.m_85850_().m_252922_();
            float tx = top.m30(), ty = top.m31(), tz = top.m32();
            int light = LightTexture.m_109885_(level.m_45517_(LightLayer.BLOCK, be.m_58899_()),
                    level.m_45517_(LightLayer.SKY, be.m_58899_()));
            float u0 = sprite.m_118409_(), u1 = sprite.m_118410_(), v0 = sprite.m_118411_(), v1 = sprite.m_118412_();
            float x0 = 0.0f, x1 = 1.0f, y0 = 0.0f, y1 = 1.5f, z = 0.5f;

            poseStack.m_85836_();
            try {
                Matrix4f pose = poseStack.m_85850_().m_252922_();
                pose.identity();
                pose.setTranslation(tx, ty, tz);
                poseStack.m_85850_().m_252943_().identity();
                VertexConsumer vc = buffers.m_6299_(RenderType.m_110452_(ATLAS));
                int overlay = OverlayTexture.f_118083_;
                vc.m_5954_(x0, y0, z, 1.0f, 1.0f, 1.0f, 1.0f, u0, v1, overlay, light, 0.0f, 0.0f, 1.0f);
                vc.m_5954_(x1, y0, z, 1.0f, 1.0f, 1.0f, 1.0f, u1, v1, overlay, light, 0.0f, 0.0f, 1.0f);
                vc.m_5954_(x1, y1, z, 1.0f, 1.0f, 1.0f, 1.0f, u1, v0, overlay, light, 0.0f, 0.0f, 1.0f);
                vc.m_5954_(x0, y1, z, 1.0f, 1.0f, 1.0f, 1.0f, u0, v0, overlay, light, 0.0f, 0.0f, 1.0f);
            } finally {
                poseStack.m_85849_();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
