package com.putzwirk.deathless_hearts.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.Constants;
import com.putzwirk.deathless_hearts.GainOverlay;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGuiHearts {
    @Unique
    private static final ResourceLocation deathless_hearts$RING = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "gain_ring");

    @Unique
    private long deathless_hearts$newestSlot = -1L;

    @Inject(method = "renderHearts", at = @At("HEAD"))
    private void deathless_hearts$trackNewestHeart(GuiGraphics graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        int hearts = Mth.ceil(maxHealth / 2.0F);
        int bonus = ClientState.bonus();
        float normalHealth = maxHealth - bonus;
        int purpleStart = bonus > 0 ? Math.max(0, (int) Math.floor(normalHealth / 2.0F)) : hearts;
        HeartRenderState.active = true;
        HeartRenderState.tinted = false;
        HeartRenderState.baseX = x;
        HeartRenderState.baseY = y;
        HeartRenderState.rowHeight = height;
        HeartRenderState.heartCount = hearts;
        HeartRenderState.purpleStart = purpleStart;
        HeartRenderState.purpleEnd = hearts;
        this.deathless_hearts$newestSlot = -1L;
        if (bonus > 0) {
            int slot = hearts - 1;
            int px = x + (slot % 10) * 8;
            int py = y - (slot / 10) * height;
            this.deathless_hearts$newestSlot = (((long) px) << 32) | (py & 0xffffffffL);
        }
    }

    @Inject(method = "renderHearts", at = @At("TAIL"))
    private void deathless_hearts$endHeartCapture(GuiGraphics graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        HeartRenderState.active = false;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void deathless_hearts$renderOverlays(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!GainOverlay.animating()) {
            return;
        }
        GainOverlay.tickSounds();
        float vignette = GainOverlay.vignetteAlpha();
        if (vignette > 0.0F) {
            int alpha = Math.min(255, (int) (vignette * 255.0F));
            graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), (alpha << 24) | 0xB44DFF);
        }
        float fade = GainOverlay.highlightFade();
        if (this.deathless_hearts$newestSlot != -1L && fade > 0.0F) {
            int px = (int) (this.deathless_hearts$newestSlot >> 32);
            int py = (int) this.deathless_hearts$newestSlot;
            int cx = px + 4;
            int cy = py + 4;
            long ms = GainOverlay.elapsedMs();
            float pulse = 0.5F + 0.5F * (float) Math.sin(ms / 80.0);
            int glowAlpha = (int) ((45.0F + 70.0F * pulse) * fade);
            int outlineAlpha = (int) ((90.0F + 165.0F * pulse) * fade);
            if (glowAlpha > 0) {
                graphics.fill(RenderType.guiOverlay(), px, py, px + 9, py + 9, (glowAlpha << 24) | 0xB44DFF);
            }
            if (outlineAlpha > 0) {
                int outline = (outlineAlpha << 24) | 0xE6B8FF;
                graphics.fill(RenderType.guiOverlay(), px - 1, py - 1, px + 10, py, outline);
                graphics.fill(RenderType.guiOverlay(), px - 1, py + 9, px + 10, py + 10, outline);
                graphics.fill(RenderType.guiOverlay(), px - 1, py, px, py + 9, outline);
                graphics.fill(RenderType.guiOverlay(), px + 9, py, px + 10, py + 9, outline);
            }
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            for (int i = 0; i < 2; i++) {
                float size = GainOverlay.ringSize(i);
                float alpha = GainOverlay.ringAlpha(i) * fade;
                if (size > 0.0F && alpha > 0.0F) {
                    int s = (int) size;
                    graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
                    graphics.blitSprite(deathless_hearts$RING, cx - s / 2, cy - s / 2, s, s);
                    graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                }
            }
            RenderSystem.disableBlend();
        }
        RenderSystem.disableDepthTest();
    }

    @Inject(method = "renderExperienceBar", at = @At("TAIL"))
    private void deathless_hearts$renderTimerBar(GuiGraphics graphics, int x, CallbackInfo ci) {
        float progress = ClientState.timerProgress();
        if (progress <= 0.0F) {
            return;
        }
        int y = graphics.guiHeight() - 32 + 3 + 4;
        int width = (int) Math.ceil(180.0F * Math.min(1.0F, progress));
        if (width <= 0) {
            return;
        }
        int left = x + 1;
        long now = System.currentTimeMillis();
        float pulse = 0.5F + 0.5F * (float) Math.sin(now / 300.0);
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.guiOverlay());
        Matrix4f matrix = graphics.pose().last().pose();
        int border = 0xFF09100C;
        int outlineLeft = left - 1;
        int outlineRight = left + width;
        deathless_hearts$addQuad(consumer, matrix, outlineLeft, y + 1, outlineRight + 1, y + 2, border);
        deathless_hearts$addQuad(consumer, matrix, outlineLeft, y, outlineLeft + 1, y + 2, border);
        deathless_hearts$addQuad(consumer, matrix, outlineRight, y, outlineRight + 1, y + 2, border);
        for (int i = 0; i < width; i++) {
            float t = width > 1 ? (float) i / (float) (width - 1) : 1.0F;
            float r = Mth.lerp(t, 44.0F, 148.0F);
            float g = Mth.lerp(t, 10.0F, 48.0F);
            float b = Mth.lerp(t, 78.0F, 228.0F);
            boolean tip = i == width - 1;
            if (tip) {
                r = Mth.lerp(pulse, 166.0F, 186.0F);
                g = Mth.lerp(pulse, 62.0F, 82.0F);
                b = 240.0F;
            } else if (i == 89 || i == 90 || (i < 89 && i % 10 == 9) || (i > 90 && i % 10 == 0)) {
                r = 16.0F;
                g = 4.0F;
                b = 26.0F;
            }
            int color = 0xFF000000 | (Mth.clamp((int) r, 0, 255) << 16) | (Mth.clamp((int) g, 0, 255) << 8) | Mth.clamp((int) b, 0, 255);
            deathless_hearts$addQuad(consumer, matrix, left + i, y, left + i + 1, y + 1, color);
        }
        graphics.flush();
    }

    @Unique
    private static void deathless_hearts$addQuad(VertexConsumer consumer, Matrix4f matrix, float x0, float y0, float x1, float y1, int color) {
        consumer.addVertex(matrix, x0, y0, 0.0F).setColor(color);
        consumer.addVertex(matrix, x0, y1, 0.0F).setColor(color);
        consumer.addVertex(matrix, x1, y1, 0.0F).setColor(color);
        consumer.addVertex(matrix, x1, y0, 0.0F).setColor(color);
    }
}
