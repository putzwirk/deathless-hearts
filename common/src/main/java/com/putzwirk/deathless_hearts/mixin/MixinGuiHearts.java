package com.putzwirk.deathless_hearts.mixin;

import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.GainOverlayRenderer;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class MixinGuiHearts {
    @Inject(method = "extractHearts", at = @At("HEAD"))
    private void deathless_hearts$beginHeartCapture(GuiGraphicsExtractor graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int oldHealth, int absorption, boolean blink, CallbackInfo ci) {
        HeartRenderState.begin(x, y, height, maxHealth, ClientState.bonus());
    }

    @Inject(method = "extractHearts", at = @At("TAIL"))
    private void deathless_hearts$endHeartCapture(GuiGraphicsExtractor graphics, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int oldHealth, int absorption, boolean blink, CallbackInfo ci) {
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
}
