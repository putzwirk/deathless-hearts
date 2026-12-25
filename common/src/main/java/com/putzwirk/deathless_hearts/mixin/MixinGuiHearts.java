package com.putzwirk.deathless_hearts.mixin;

import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.GainOverlayRenderer;
import com.putzwirk.deathless_hearts.HeartRenderState;
import com.putzwirk.deathless_hearts.TimerBarRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGuiHearts {
    @Inject(method = "renderHearts", at = @At("HEAD"))
    private void deathless_hearts$beginHeartCapture(PoseStack pose, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        HeartRenderState.begin(x, y, height, maxHealth, ClientState.bonus());
    }

    @Inject(method = "renderHearts", at = @At("TAIL"))
    private void deathless_hearts$endHeartCapture(PoseStack pose, Player player, int x, int y, int height, int offsetHeartIndex, float maxHealth, int currentHealth, int displayHealth, int absorptionAmount, boolean renderHighlight, CallbackInfo ci) {
        HeartRenderState.end();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void deathless_hearts$beginFrame(PoseStack pose, float partialTick, CallbackInfo ci) {
        HeartRenderState.hasHighlight = false;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void deathless_hearts$renderOverlays(PoseStack pose, float partialTick, CallbackInfo ci) {
        GainOverlayRenderer.render(pose);
    }

    @Inject(method = "renderExperienceBar", at = @At("TAIL"))
    private void deathless_hearts$renderTimerBar(PoseStack pose, int x, CallbackInfo ci) {
        TimerBarRenderer.render(pose, Minecraft.getInstance().getWindow().getGuiScaledHeight(), x, ClientState.timerProgress());
    }
}
