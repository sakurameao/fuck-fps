package com.yuchao.blockcull;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Presentation-layer frame generation (works with Oculus/Iris and TaCZ because it only
 * post-processes the finished back buffer, never re-runs GameRenderer).
 *
 * Between the previous presented frame A and the current one B, N-1 blended frames are
 * presented: Ck = (k/N)*B + (1-k/N)*A, then B is presented as the real frame.
 */
public final class FrameBlend {

    private static int texA = -1;
    private static int texB = -1;
    private static boolean hasPrev;
    private static long windowStart = System.nanoTime();
    private static int framesReal;
    private static int framesGen;
    private static int lastReal;
    private static int lastShown;
    private static int lastGen;

    private FrameBlend() {
    }

    public static void beforeSwap(Minecraft mc, Window window) {
        if (!BlockCullConfig.frameInterpolation()) {
            return;
        }
        int count = BlockCullConfig.frameGenCount();
        if (count < 2) {
            return;
        }
        int w = window.m_85441_();
        int h = window.m_85442_();
        if (w <= 0 || h <= 0 || mc.f_91063_ == null) {
            return;
        }
        ShaderInstance shader = mc.f_91063_.f_172635_;
        if (shader == null) {
            return;
        }
        try {
            if (texA < 0) {
                texA = newTexture();
            }
            if (texB < 0) {
                texB = newTexture();
            }
            copyBackbuffer(texB, w, h);
            if (hasPrev) {
                for (int k = 1; k < count; k++) {
                    drawTexture(mc, shader, texB, w, h, 1.0f);
                    drawTexture(mc, shader, texA, w, h, 1.0f - (float) k / (float) count);
                    window.m_85435_();
                }
            }
            // leave the real frame B in the back buffer for the vanilla swap
            drawTexture(mc, shader, texB, w, h, 1.0f);
            int generated = hasPrev ? count - 1 : 0;
            int tmp = texA;
            texA = texB;
            texB = tmp;
            hasPrev = true;
            note(generated);
        } catch (Throwable ignored) {
        }
    }

    private static void note(int generated) {
        long now = System.nanoTime();
        framesReal++;
        framesGen += generated;
        if (now - windowStart >= 1_000_000_000L) {
            lastReal = framesReal;
            lastGen = framesGen;
            lastShown = framesReal + framesGen;
            framesReal = 0;
            framesGen = 0;
            windowStart = now;
        }
    }

    /** {real fps, displayed fps, generated per second} over the last completed second. */
    public static int[] stats() {
        return new int[]{lastReal, lastShown, lastGen};
    }

    private static int newTexture() {
        int id = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 33071);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 33071);
        return id;
    }

    /** Copy the current back buffer into the given texture (texture v=0 is the bottom row). */
    private static void copyBackbuffer(int tex, int w, int h) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 0, 0, w, h, 0);
    }

    private static void drawTexture(Minecraft mc, ShaderInstance shader, int tex, int w, int h, float alpha) {
        GL11.glViewport(0, 0, w, h);
        GlStateManager._disableDepthTest();
        GlStateManager._depthMask(false);
        if (alpha < 1.0f) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(770, 771, 1, 771);
        } else {
            RenderSystem.disableBlend();
        }
        shader.m_173350_("DiffuseSampler", Integer.valueOf(tex));
        Matrix4f proj = new Matrix4f().setOrtho(0.0f, (float) w, (float) h, 0.0f, 1000.0f, 3000.0f);
        RenderSystem.setProjectionMatrix(proj, VertexSorting.f_276633_);
        if (shader.f_173308_ != null) {
            shader.f_173308_.m_5679_(new Matrix4f().translation(0.0f, 0.0f, -2000.0f));
        }
        if (shader.f_173309_ != null) {
            shader.f_173309_.m_5679_(proj);
        }
        shader.m_173363_();

        float fw = (float) w;
        float fh = (float) h;
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        BufferBuilder bb = Tesselator.m_85913_().m_85915_();
        bb.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85819_);
        bb.m_5483_(0.0, fh, 0.0);
        bb.m_7421_(0.0f, 0.0f);
        bb.m_6122_(255, 255, 255, a);
        bb.m_5752_();
        bb.m_5483_(fw, fh, 0.0);
        bb.m_7421_(1.0f, 0.0f);
        bb.m_6122_(255, 255, 255, a);
        bb.m_5752_();
        bb.m_5483_(fw, 0.0, 0.0);
        bb.m_7421_(1.0f, 1.0f);
        bb.m_6122_(255, 255, 255, a);
        bb.m_5752_();
        bb.m_5483_(0.0, 0.0, 0.0);
        bb.m_7421_(0.0f, 1.0f);
        bb.m_6122_(255, 255, 255, a);
        bb.m_5752_();
        BufferUploader.m_231209_(bb.m_231175_());
        shader.m_173362_();
        GlStateManager._depthMask(true);
        RenderSystem.disableBlend();
    }
}
