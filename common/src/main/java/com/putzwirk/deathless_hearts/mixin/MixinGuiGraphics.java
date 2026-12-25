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
    @Inject(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V", at = @At("HEAD"))
    private void deathless_hearts$tintBonusHeart(ResourceLocation texture, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight, CallbackInfo ci) {
        if (HeartRenderState.applyTint(texture, uOffset, x, y)) {
            RenderSystem.setShaderColor(HeartRenderState.TINT_RED, HeartRenderState.TINT_GREEN, HeartRenderState.TINT_BLUE, 1.0F);
        }
    }

    @Inject(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V", at = @At("RETURN"))
    private void deathless_hearts$clearBonusTint(ResourceLocation texture, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight, CallbackInfo ci) {
        if (HeartRenderState.clearTint()) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
