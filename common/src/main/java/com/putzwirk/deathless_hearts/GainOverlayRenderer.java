package com.putzwirk.deathless_hearts;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Matrix4f;

public final class GainOverlayRenderer {
    private static final ResourceLocation RING_TEXTURE = new ResourceLocation(Constants.MOD_ID, "textures/gui/sprites/gain_ring.png");
    private static final int RING_TEXTURE_SIZE = 128;
    private static final int VIGNETTE_COLOR = 0xB44DFF;
    private static final int GLOW_COLOR = 0xB44DFF;
    private static final int OUTLINE_COLOR = 0xE6B8FF;
    private static final int HEART_SIZE = 9;
    private static final int GLOW_CORE = 0xFFB44DFF;
    private static final int OUTLINE_CORE = 0xFFE6B8FF;

    private GainOverlayRenderer() {
    }

    public static void render(PoseStack pose) {
        if (!GainOverlay.animating()) {
            return;
        }
        int width = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int height = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScaledHeight();
        renderVignette(pose, width, height);
        renderHeartHighlight(pose);
        RenderSystem.disableDepthTest();
    }

    private static void renderVignette(PoseStack pose, int width, int height) {
        float vignette = GainOverlay.vignetteAlpha();
        if (vignette <= 0.0F) {
            return;
        }
        int alpha = Math.min(255, (int) (vignette * 255.0F));
        GuiComponent.fill(pose, 0, 0, width, height, (alpha << 24) | VIGNETTE_COLOR);
    }

    private static void renderHeartHighlight(PoseStack pose) {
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
            GuiComponent.fill(pose, px, py, px + HEART_SIZE, py + HEART_SIZE, (glowAlpha << 24) | GLOW_COLOR);
        }
        if (outlineAlpha > 0) {
            int outline = (outlineAlpha << 24) | OUTLINE_COLOR;
            GuiComponent.fill(pose, px - 1, py - 1, px + HEART_SIZE + 1, py, outline);
            GuiComponent.fill(pose, px - 1, py + HEART_SIZE, px + HEART_SIZE + 1, py + HEART_SIZE + 1, outline);
            GuiComponent.fill(pose, px - 1, py, px, py + HEART_SIZE, outline);
            GuiComponent.fill(pose, px + HEART_SIZE, py, px + HEART_SIZE + 1, py + HEART_SIZE, outline);
        }
        renderRings(pose, cx, cy, fade);
    }

    private static void renderRings(PoseStack pose, int centerX, int centerY, float fade) {
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, RING_TEXTURE);
        for (int i = 0; i < GainOverlay.ringCount(); i++) {
            float size = GainOverlay.ringSize(i);
            float alpha = GainOverlay.ringAlpha(i) * fade;
            if (size > 0.0F && alpha > 0.0F) {
                int spriteSize = (int) size;
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
                GuiComponent.blit(pose, centerX - spriteSize / 2, centerY - spriteSize / 2, 0.0F, 0.0F,
                        spriteSize, spriteSize, RING_TEXTURE_SIZE, RING_TEXTURE_SIZE);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        RenderSystem.disableBlend();
    }
}
