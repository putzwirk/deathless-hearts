package com.putzwirk.deathless_hearts;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import com.mojang.math.Matrix4f;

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

    public static void render(PoseStack pose, int screenHeight, int x, float progress) {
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
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder consumer = tesselator.getBuilder();
        consumer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = pose.last().pose();
        addQuad(consumer, matrix, left - 1, y + 1, left + width + 1, y + 2, BORDER_COLOR);
        addQuad(consumer, matrix, left - 1, y, left, y + 2, BORDER_COLOR);
        addQuad(consumer, matrix, left + width, y, left + width + 1, y + 2, BORDER_COLOR);
        for (int i = 0; i < width; i++) {
            addQuad(consumer, matrix, left + i, y, left + i + 1, y + 1, colorAt(i, width, pulse));
        }
        tesselator.end();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    static int colorAt(int index, int width, float pulse) {
        if (index == width - 1) {
            return packRgb(
                    Mth.lerp(pulse, TIP_RED_MIN, TIP_RED_MAX),
                    Mth.lerp(pulse, TIP_GREEN_MIN, TIP_GREEN_MAX),
                    TIP_BLUE);
        }
        if (isSeparator(index)) {
            return SEPARATOR_COLOR;
        }
        float t = width > 1 ? (float) index / (float) (width - 1) : 1.0F;
        return packRgb(
                Mth.lerp(t, START_RED, END_RED),
                Mth.lerp(t, START_GREEN, END_GREEN),
                Mth.lerp(t, START_BLUE, END_BLUE));
    }

    private static boolean isSeparator(int index) {
        return index == CENTER_LEFT || index == CENTER_RIGHT
                || (index < CENTER_LEFT && index % DIVIDER_SPACING == FIRST_SEPARATOR_OFFSET)
                || (index > CENTER_RIGHT && index % DIVIDER_SPACING == 0);
    }

    private static int packRgb(float red, float green, float blue) {
        return 0xFF000000
                | (Mth.clamp((int) red, 0, 255) << 16)
                | (Mth.clamp((int) green, 0, 255) << 8)
                | Mth.clamp((int) blue, 0, 255);
    }

    private static void addQuad(VertexConsumer consumer, Matrix4f pose, float x0, float y0, float x1, float y1, int color) {
        consumer.vertex(pose, x0, y0, 0.0F).color(color).endVertex();
        consumer.vertex(pose, x0, y1, 0.0F).color(color).endVertex();
        consumer.vertex(pose, x1, y1, 0.0F).color(color).endVertex();
        consumer.vertex(pose, x1, y0, 0.0F).color(color).endVertex();
    }
}
