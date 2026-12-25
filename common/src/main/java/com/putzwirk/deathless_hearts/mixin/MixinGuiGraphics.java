package com.putzwirk.deathless_hearts.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class MixinGuiGraphics {
    @Inject(method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V", at = @At("HEAD"))
    private void deathless_hearts$tintBonusHeart(ResourceLocation sprite, int x, int y, int width, int height, CallbackInfo ci) {
        HeartRenderState.tinted = false;
        if (!HeartRenderState.active || HeartRenderState.purpleStart >= HeartRenderState.purpleEnd || HeartRenderState.rowHeight <= 0) {
            return;
        }
        String path = sprite.getPath();
        if (!sprite.getNamespace().equals("minecraft") || !path.startsWith("hud/heart/")
                || path.contains("container") || path.contains("absorbing")) {
            return;
        }
        int row = Math.round((HeartRenderState.baseY - y) / (float) HeartRenderState.rowHeight);
        if (row < 1) {
            return;
        }
        int col = Math.round((x - HeartRenderState.baseX) / 8.0F);
        if (col < 0 || col > 9) {
            return;
        }
        int slot = row * 10 + col;
        if (slot < HeartRenderState.purpleStart || slot >= HeartRenderState.purpleEnd) {
            return;
        }
        HeartRenderState.tinted = true;
        RenderSystem.setShaderColor(0.55F, 0.55F, 8.0F, 1.0F);
    }

    @Inject(method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V", at = @At("RETURN"))
    private void deathless_hearts$clearBonusTint(ResourceLocation sprite, int x, int y, int width, int height, CallbackInfo ci) {
        if (HeartRenderState.tinted) {
            HeartRenderState.tinted = false;
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
