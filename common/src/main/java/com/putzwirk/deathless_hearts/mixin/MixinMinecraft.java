package com.putzwirk.deathless_hearts.mixin;

import com.putzwirk.deathless_hearts.ClientInputTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Inject(method = "tick", at = @At("TAIL"))
    private void deathless_hearts$tick(CallbackInfo ci) {
        ClientInputTracker.tick();
    }
}
