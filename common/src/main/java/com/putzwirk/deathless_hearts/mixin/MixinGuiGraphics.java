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
        if (HeartRenderState.applyTint(sprite, x, y)) {
            RenderSystem.setShaderColor(HeartRenderState.TINT_RED, HeartRenderState.TINT_GREEN, HeartRenderState.TINT_BLUE, 1.0F);
        }
    }

    @Inject(method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V", at = @At("RETURN"))
    private void deathless_hearts$clearBonusTint(ResourceLocation sprite, int x, int y, int width, int height, CallbackInfo ci) {
        if (HeartRenderState.clearTint()) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
