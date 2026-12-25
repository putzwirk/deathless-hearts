package com.putzwirk.deathless_hearts.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.putzwirk.deathless_hearts.HeartRenderState;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public class MixinGuiHeartTint {
    @Redirect(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;blit(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIII)V"))
    private void deathless_hearts$tintBonusHeart(Gui gui, PoseStack pose, int x, int y, int u, int v, int width, int height) {
        boolean container = u == 16 || u == 25;
        boolean tint = !container && HeartRenderState.isPurpleSlot(x, y);
        if (tint) {
            RenderSystem.setShaderColor(HeartRenderState.TINT_RED, HeartRenderState.TINT_GREEN, HeartRenderState.TINT_BLUE, 1.0F);
        }
        gui.blit(pose, x, y, u, v, width, height);
        if (tint) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
