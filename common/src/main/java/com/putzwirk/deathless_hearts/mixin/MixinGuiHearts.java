package com.putzwirk.deathless_hearts.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.GainOverlayRenderer;
import com.putzwirk.deathless_hearts.HeartRenderPipelines;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGuiHearts {
    @Inject(method = "extractHearts", at = @At("HEAD"))
    private void deathless_hearts$beginHeartCapture(GuiGraphicsExtractor graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        HeartRenderState.begin(x, y, height, maxHealth, ClientState.bonus());
    }

    @Inject(method = "extractHearts", at = @At("TAIL"))
    private void deathless_hearts$endHeartCapture(GuiGraphicsExtractor graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        HeartRenderState.end();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void deathless_hearts$beginFrame(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        HeartRenderState.hasHighlight = false;
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void deathless_hearts$renderOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        GainOverlayRenderer.render(graphics);
    }

    @Redirect(method = "extractHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void deathless_hearts$blitTintedHeart(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        if (HeartRenderState.applyTint(sprite, x, y)) {
            graphics.blitSprite(HeartRenderPipelines.PURPLE_HEART, sprite, x, y, width, height);
            HeartRenderState.clearTint();
        } else {
            graphics.blitSprite(pipeline, sprite, x, y, width, height);
        }
    }
}
