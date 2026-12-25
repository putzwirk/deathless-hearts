package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public final class GainOverlayRenderer {
    private static final ResourceLocation RING_TEXTURE = new ResourceLocation(Constants.MOD_ID, "textures/gui/sprites/gain_ring.png");
    private static final int RING_TEXTURE_SIZE = 128;
    private static final int VIGNETTE_COLOR = 0xB44DFF;
    private static final int GLOW_COLOR = 0xB44DFF;
    private static final int OUTLINE_COLOR = 0xE6B8FF;
    private static final int HEART_SIZE = 9;

    private GainOverlayRenderer() {
    }

    public static void render(int width, int height) {
        if (!GainOverlay.animating()) {
            return;
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        renderVignette(width, height);
        renderHeartHighlight();
    }

    private static void renderVignette(int width, int height) {
        float vignette = GainOverlay.vignetteAlpha();
        if (vignette <= 0.0F) {
            return;
        }
        int alpha = Math.min(255, (int) (vignette * 255.0F));
        Gui.drawRect(0, 0, width, height, (alpha << 24) | VIGNETTE_COLOR);
    }

    private static void renderHeartHighlight() {
        float fade = GainOverlay.highlightFade();
        if (!HeartRenderState.hasHighlight || fade <= 0.0F) {
            return;
        }
        int px = HeartRenderState.highlightX;
        int py = HeartRenderState.highlightY;
        int cx = px + HEART_SIZE / 2;
        int cy = py + HEART_SIZE / 2;
        long ms = GainOverlay.elapsedMs();
        float pulse = 0.5F + 0.5F * (float) Math.sin(ms / 80.0);
        int glowAlpha = (int) ((45.0F + 70.0F * pulse) * fade);
        int outlineAlpha = (int) ((90.0F + 165.0F * pulse) * fade);
        if (glowAlpha > 0) {
            Gui.drawRect(px, py, px + HEART_SIZE, py + HEART_SIZE, (glowAlpha << 24) | GLOW_COLOR);
        }
        if (outlineAlpha > 0) {
            int outline = (outlineAlpha << 24) | OUTLINE_COLOR;
            Gui.drawRect(px - 1, py - 1, px + HEART_SIZE + 1, py, outline);
            Gui.drawRect(px - 1, py + HEART_SIZE, px + HEART_SIZE + 1, py + HEART_SIZE + 1, outline);
            Gui.drawRect(px - 1, py, px, py + HEART_SIZE, outline);
            Gui.drawRect(px + HEART_SIZE, py, px + HEART_SIZE + 1, py + HEART_SIZE, outline);
        }
        renderRings(cx, cy, fade);
    }

    private static void renderRings(int centerX, int centerY, float fade) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(RING_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        for (int i = 0; i < GainOverlay.ringCount(); i++) {
            float size = GainOverlay.ringSize(i);
            float alpha = GainOverlay.ringAlpha(i) * fade;
            if (size > 0.0F && alpha > 0.0F) {
                int spriteSize = (int) size;
                GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
                Gui.drawScaledCustomSizeModalRect(centerX - spriteSize / 2, centerY - spriteSize / 2,
                        0.0F, 0.0F, RING_TEXTURE_SIZE, RING_TEXTURE_SIZE, spriteSize, spriteSize,
                        RING_TEXTURE_SIZE, RING_TEXTURE_SIZE);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
