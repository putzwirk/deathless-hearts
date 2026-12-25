package com.putzwirk.deathless_hearts.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.putzwirk.deathless_hearts.HeartRenderState;
import com.putzwirk.deathless_hearts.HeartTintRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class MixinGuiGraphics {
    @ModifyVariable(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V", at = @At("HEAD"), argsOnly = true)
    private RenderPipeline deathless_hearts$tintBonusHeart(RenderPipeline value, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color) {
        if (HeartRenderState.applyTint(sprite, x, y)) {
            return HeartTintRenderer.pipeline();
        }
        return value;
    }

    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V", at = @At("RETURN"))
    private void deathless_hearts$clearBonusTint(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color, CallbackInfo ci) {
        HeartRenderState.clearTint();
    }
}
