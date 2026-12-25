package com.putzwirk.deathless_hearts.mixin;

import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.TimerBarRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceBarRenderer.class)
public class MixinExperienceBarRenderer {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void deathless_hearts$renderTimerBar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        TimerBarRenderer.render(graphics, (graphics.guiWidth() - 182) / 2, ClientState.timerProgress());
    }
}
