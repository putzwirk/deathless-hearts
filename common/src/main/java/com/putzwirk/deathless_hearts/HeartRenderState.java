package com.putzwirk.deathless_hearts;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class HeartRenderState {
    public static final float TINT_RED = 0.55F;
    public static final float TINT_GREEN = 0.55F;
    public static final float TINT_BLUE = 8.0F;

    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final String HEART_PATH_PREFIX = "hud/heart/";
    private static final int HEARTS_PER_ROW = 10;
    private static final int HEART_SPACING = 8;

    public static boolean active;
    public static boolean tinted;
    public static boolean hasHighlight;
    public static int baseX;
    public static int baseY;
    public static int rowHeight;
    public static int heartCount;
    public static int purpleStart;
    public static int purpleEnd;
    public static int highlightX;
    public static int highlightY;

    private HeartRenderState() {
    }

    public static void begin(int x, int y, int height, float maxHealth, int bonus) {
        int hearts = Mth.ceil(maxHealth / 2.0F);
        float normalHealth = maxHealth - bonus;
        int firstPurpleSlot = bonus > 0 ? Math.max(0, (int) Math.floor(normalHealth / 2.0F)) : hearts;
        active = true;
        tinted = false;
        baseX = x;
        baseY = y;
        rowHeight = height;
        heartCount = hearts;
        purpleStart = firstPurpleSlot;
        purpleEnd = hearts;
        hasHighlight = bonus > 0;
        if (hasHighlight) {
            int newestSlot = hearts - 1;
            highlightX = x + (newestSlot % HEARTS_PER_ROW) * HEART_SPACING;
            highlightY = y - (newestSlot / HEARTS_PER_ROW) * height;
        }
    }

    public static void end() {
        active = false;
    }

    public static boolean applyTint(Identifier sprite, int x, int y) {
        tinted = false;
        if (!active || purpleStart >= purpleEnd || rowHeight <= 0) {
            return false;
        }
        String path = sprite.getPath();
        if (!sprite.getNamespace().equals(VANILLA_NAMESPACE) || !path.startsWith(HEART_PATH_PREFIX)
                || path.contains("container") || path.contains("absorbing")) {
            return false;
        }
        int row = Math.round((baseY - y) / (float) rowHeight);
        if (row < 0) {
            return false;
        }
        int col = Math.round((x - baseX) / (float) HEART_SPACING);
        if (col < 0 || col >= HEARTS_PER_ROW) {
            return false;
        }
        int slot = row * HEARTS_PER_ROW + col;
        if (slot < purpleStart || slot >= purpleEnd) {
            return false;
        }
        tinted = true;
        return true;
    }

    public static Identifier purpleSprite(Identifier sprite) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, "purple_heart/" + sprite.getPath().substring(HEART_PATH_PREFIX.length()));
    }

    public static boolean clearTint() {
        if (!tinted) {
            return false;
        }
        tinted = false;
        return true;
    }
}
