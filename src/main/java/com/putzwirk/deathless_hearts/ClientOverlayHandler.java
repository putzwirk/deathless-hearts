package com.putzwirk.deathless_hearts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientOverlayHandler {
    @SubscribeEvent
    public void onRenderPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            HeartRenderState.hasHighlight = false;
            return;
        }
        if (event.getType() != RenderGameOverlayEvent.ElementType.HEALTH) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) {
            return;
        }
        renderHearts(mc, event);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onRenderPost(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.EXPERIENCE) {
            int width = event.getResolution().getScaledWidth();
            int height = event.getResolution().getScaledHeight();
            TimerBarRenderer.render(height, width / 2 - 91, ClientState.timerProgress());
            return;
        }
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            GainOverlayRenderer.render(event.getResolution().getScaledWidth(), event.getResolution().getScaledHeight());
        }
    }

    private static void renderHearts(Minecraft mc, RenderGameOverlayEvent.Pre event) {
        EntityPlayer player = mc.getRenderViewEntity() instanceof EntityPlayer ? (EntityPlayer) mc.getRenderViewEntity() : mc.player;
        int width = event.getResolution().getScaledWidth();
        int height = event.getResolution().getScaledHeight();
        float maxHealth = player.getMaxHealth();
        int health = MathHelper.ceil(player.getHealth());
        int maxHealthInt = MathHelper.ceil(maxHealth);
        int absorption = MathHelper.ceil(player.getAbsorptionAmount());
        int normalHearts = MathHelper.ceil(maxHealth / 2.0F);
        int totalHearts = normalHearts + MathHelper.ceil(absorption / 2.0F);
        int rows = MathHelper.ceil((maxHealth + absorption) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (rows - 2), 3);
        int left = width / 2 - 91;
        int bottomY = height - 39;
        HeartRenderState.begin(left, bottomY, rowHeight, maxHealth, ClientState.bonus());
        mc.getTextureManager().bindTexture(Gui.ICONS);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int typeOffset = 16;
        if (player.isPotionActive(MobEffects.POISON)) {
            typeOffset += 36;
        } else if (player.isPotionActive(MobEffects.WITHER)) {
            typeOffset += 72;
        }
        int hardcore = player.world.getWorldInfo().isHardcoreModeEnabled() ? 5 : 0;
        int textureV = 9 * hardcore;
        int regenSlot = -1;
        if (player.isPotionActive(MobEffects.REGENERATION)) {
            regenSlot = player.ticksExisted % MathHelper.ceil(maxHealth + 5.0F);
        }
        for (int slot = totalHearts - 1; slot >= 0; slot--) {
            int col = slot % 10;
            int row = slot / 10;
            int x = left + col * 8;
            int y = bottomY - row * rowHeight;
            if (health <= 4) {
                y += player.ticksExisted % 2;
            }
            if (slot == regenSlot) {
                y -= 2;
            }
            drawSprite(x, y, 16, textureV);
            if (slot < normalHearts) {
                int remaining = health - slot * 2;
                boolean purple = slot >= HeartRenderState.purpleStart && slot < HeartRenderState.purpleEnd;
                if (remaining <= 0) {
                    continue;
                }
                if (purple) {
                    String prefix = player.isPotionActive(MobEffects.POISON) ? "poisoned_"
                            : player.isPotionActive(MobEffects.WITHER) ? "withered_" : "";
                    String state = remaining >= 2 ? "full" : "half";
                    String hard = hardcore != 0 ? "hardcore_" : "";
                    ResourceLocation texture = new ResourceLocation(Constants.MOD_ID,
                            "textures/gui/sprites/purple_heart/" + prefix + hard + state + ".png");
                    mc.getTextureManager().bindTexture(texture);
                    Gui.drawScaledCustomSizeModalRect(x, y, 0.0F, 0.0F, 9, 9, 9, 9, 9.0F, 9.0F);
                    mc.getTextureManager().bindTexture(Gui.ICONS);
                } else if (remaining >= 2) {
                    drawSprite(x, y, typeOffset + 36, textureV);
                } else {
                    drawSprite(x, y, typeOffset + 45, textureV);
                }
            } else {
                int remaining = absorption - (slot - normalHearts) * 2;
                if (remaining >= 2) {
                    drawSprite(x, y, typeOffset + 144, textureV);
                } else if (remaining == 1) {
                    drawSprite(x, y, typeOffset + 153, textureV);
                }
            }
        }
        HeartRenderState.end();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawSprite(int x, int y, int u, int v) {
        Gui.drawScaledCustomSizeModalRect(x, y, (float) u, (float) v, 9, 9, 9, 9, 256.0F, 256.0F);
    }
}
