package com.yuchao.blockcull;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws the frame-generation stats: real FPS -> displayed FPS (+generated per second). */
@Mod.EventBusSubscriber(modid = BlockCull.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HudOverlay {

    private HudOverlay() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!BlockCullConfig.showFrameStats() || !BlockCullConfig.frameInterpolation()) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        event.getGuiGraphics().m_280488_(mc.f_91062_, text(), 4, 4, 0xFFFFFF);
    }

    @SubscribeEvent
    public static void onDebugText(CustomizeGuiOverlayEvent.DebugText event) {
        if (!BlockCullConfig.frameInterpolation()) {
            return;
        }
        event.getLeft().add(text());
    }

    private static String text() {
        int[] s = FrameBlend.stats();
        return "fuck fps: " + s[0] + " -> " + s[1] + " fps (+" + s[2] + " gen/s)";
    }
}
