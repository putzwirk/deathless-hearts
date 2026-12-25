package com.putzwirk.deathless_hearts;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;

public final class TimerBarRenderer {
    private static final int MAX_WIDTH = 180;
    private static final int BORDER_COLOR = 0xFF09100C;
    private static final int SEPARATOR_COLOR = 0xFF10041A;
    private static final float START_RED = 44.0F;
    private static final float START_GREEN = 10.0F;
    private static final float START_BLUE = 78.0F;
    private static final float END_RED = 148.0F;
    private static final float END_GREEN = 48.0F;
    private static final float END_BLUE = 228.0F;
    private static final float TIP_RED_MIN = 166.0F;
    private static final float TIP_RED_MAX = 186.0F;
    private static final float TIP_GREEN_MIN = 62.0F;
    private static final float TIP_GREEN_MAX = 82.0F;
    private static final float TIP_BLUE = 240.0F;
    private static final int FIRST_SEPARATOR_OFFSET = 9;
    private static final int CENTER_LEFT = 89;
    private static final int CENTER_RIGHT = 90;
    private static final int DIVIDER_SPACING = 10;

    private TimerBarRenderer() {
    }

    public static void render(int screenHeight, int x, float progress) {
        if (progress <= 0.0F) {
            return;
        }
        int y = screenHeight - 32 + 3 + 4;
        int width = (int) Math.ceil(MAX_WIDTH * Math.min(1.0F, progress));
        if (width <= 0) {
            return;
        }
        int left = x + 1;
        float pulse = 0.5F + 0.5F * (float) Math.sin(System.currentTimeMillis() / 300.0);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        addQuad(buffer, left - 1, y + 1, left + width + 1, y + 2, BORDER_COLOR);
        addQuad(buffer, left - 1, y, left, y + 2, BORDER_COLOR);
        addQuad(buffer, left + width, y, left + width + 1, y + 2, BORDER_COLOR);
        for (int i = 0; i < width; i++) {
            addQuad(buffer, left + i, y, left + i + 1, y + 1, colorAt(i, width, pulse));
        }
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    static int colorAt(int index, int width, float pulse) {
        if (index == width - 1) {
            return packRgb(
                    MathHelper.clamp(pulse, 0.0F, 1.0F) * (TIP_RED_MAX - TIP_RED_MIN) + TIP_RED_MIN,
                    MathHelper.clamp(pulse, 0.0F, 1.0F) * (TIP_GREEN_MAX - TIP_GREEN_MIN) + TIP_GREEN_MIN,
                    TIP_BLUE);
        }
        if (isSeparator(index)) {
            return SEPARATOR_COLOR;
        }
        float t = width > 1 ? (float) index / (float) (width - 1) : 1.0F;
        return packRgb(
                START_RED + (END_RED - START_RED) * t,
                START_GREEN + (END_GREEN - START_GREEN) * t,
                START_BLUE + (END_BLUE - START_BLUE) * t);
    }

    private static boolean isSeparator(int index) {
        return index == CENTER_LEFT || index == CENTER_RIGHT
                || (index < CENTER_LEFT && index % DIVIDER_SPACING == FIRST_SEPARATOR_OFFSET)
                || (index > CENTER_RIGHT && index % DIVIDER_SPACING == 0);
    }

    private static int packRgb(float red, float green, float blue) {
        return 0xFF000000
                | (MathHelper.clamp((int) red, 0, 255) << 16)
                | (MathHelper.clamp((int) green, 0, 255) << 8)
                | MathHelper.clamp((int) blue, 0, 255);
    }

    private static void addQuad(BufferBuilder buffer, float x0, float y0, float x1, float y1, int color) {
        float alpha = (float) (color >> 24 & 255) / 255.0F;
        float red = (float) (color >> 16 & 255) / 255.0F;
        float green = (float) (color >> 8 & 255) / 255.0F;
        float blue = (float) (color & 255) / 255.0F;
        buffer.pos(x0, y1, 0.0D).color(red, green, blue, alpha).endVertex();
        buffer.pos(x1, y1, 0.0D).color(red, green, blue, alpha).endVertex();
        buffer.pos(x1, y0, 0.0D).color(red, green, blue, alpha).endVertex();
        buffer.pos(x0, y0, 0.0D).color(red, green, blue, alpha).endVertex();
    }
}
