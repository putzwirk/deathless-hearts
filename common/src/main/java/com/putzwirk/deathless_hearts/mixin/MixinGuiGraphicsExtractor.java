package com.putzwirk.deathless_hearts.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public class MixinGuiGraphicsExtractor {
    @ModifyVariable(method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Identifier deathless_hearts$tintBonusHeart(Identifier sprite, RenderPipeline pipeline, Identifier original, int x, int y, int width, int height) {
        if (HeartRenderState.applyTint(original, x, y)) {
            return HeartRenderState.purpleSprite(original);
        }
        return sprite;
    }

    @Inject(method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", at = @At("RETURN"))
    private void deathless_hearts$clearBonusTint(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, CallbackInfo ci) {
        HeartRenderState.clearTint();
    }
}
