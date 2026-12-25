package com.putzwirk.deathless_hearts;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class GainOverlayRenderer {
    private static final ResourceLocation RING_TEXTURE = Ids.id("textures/gui/sprites/gain_ring.png");
    private static final int RING_TEXTURE_SIZE = 128;
    private static final int VIGNETTE_COLOR = 0xB44DFF;
    private static final int GLOW_COLOR = 0xB44DFF;
    private static final int OUTLINE_COLOR = 0xE6B8FF;
    private static final int HEART_SIZE = 9;

    private GainOverlayRenderer() {
    }

    public static void render(GuiGraphics graphics) {
        if (!GainOverlay.animating()) {
            return;
        }
        renderVignette(graphics);
        renderHeartHighlight(graphics);
        RenderSystem.disableDepthTest();
    }

    private static void renderVignette(GuiGraphics graphics) {
        float vignette = GainOverlay.vignetteAlpha();
        if (vignette <= 0.0F) {
            return;
        }
        int alpha = Math.min(255, (int) (vignette * 255.0F));
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), (alpha << 24) | VIGNETTE_COLOR);
    }

    private static void renderHeartHighlight(GuiGraphics graphics) {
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
            graphics.fill(RenderType.guiOverlay(), px, py, px + HEART_SIZE, py + HEART_SIZE, (glowAlpha << 24) | GLOW_COLOR);
        }
        if (outlineAlpha > 0) {
            int outline = (outlineAlpha << 24) | OUTLINE_COLOR;
            graphics.fill(RenderType.guiOverlay(), px - 1, py - 1, px + HEART_SIZE + 1, py, outline);
            graphics.fill(RenderType.guiOverlay(), px - 1, py + HEART_SIZE, px + HEART_SIZE + 1, py + HEART_SIZE + 1, outline);
            graphics.fill(RenderType.guiOverlay(), px - 1, py, px, py + HEART_SIZE, outline);
            graphics.fill(RenderType.guiOverlay(), px + HEART_SIZE, py, px + HEART_SIZE + 1, py + HEART_SIZE, outline);
        }
        renderRings(graphics, cx, cy, fade);
    }

    private static void renderRings(GuiGraphics graphics, int centerX, int centerY, float fade) {
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int i = 0; i < GainOverlay.ringCount(); i++) {
            float size = GainOverlay.ringSize(i);
            float alpha = GainOverlay.ringAlpha(i) * fade;
            if (size > 0.0F && alpha > 0.0F) {
                int spriteSize = (int) size;
                graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
                graphics.blit(RING_TEXTURE, centerX - spriteSize / 2, centerY - spriteSize / 2, spriteSize, spriteSize,
                        0.0F, 0.0F, RING_TEXTURE_SIZE, RING_TEXTURE_SIZE, RING_TEXTURE_SIZE, RING_TEXTURE_SIZE);
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        RenderSystem.disableBlend();
    }
}
