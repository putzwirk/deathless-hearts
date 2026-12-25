package com.putzwirk.deathless_hearts;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public final class BonusHealth {
    private static final double LEGACY_BASE_HEALTH = 20.0;
    private static final double BASE_TOLERANCE = 1.0E-6;
    private static final UUID MODIFIER_ID = UUID.fromString("6f0d2b5e-3c17-4b8a-9f4d-0f4c9f5e2a11");
    private static final String MODIFIER_NAME = "deathless_hearts:bonus_health";

    private BonusHealth() {
    }

    public static void migrateLegacyBase(ServerPlayer player, int bonus) {
        if (bonus <= 0) {
            return;
        }
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null && Math.abs(attribute.getBaseValue() - (LEGACY_BASE_HEALTH + bonus)) < BASE_TOLERANCE) {
            attribute.setBaseValue(LEGACY_BASE_HEALTH);
        }
    }

    public static void apply(ServerPlayer player, int bonus) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.removeModifier(MODIFIER_ID);
            if (bonus > 0) {
                attribute.addTransientModifier(new AttributeModifier(MODIFIER_ID, MODIFIER_NAME, bonus, AttributeModifier.Operation.ADDITION));
            }
        }
        float maxHealth = player.getMaxHealth();
        if (player.getHealth() > maxHealth) {
            player.setHealth(maxHealth);
        }
    }

    public static boolean matches(ServerPlayer player, int bonus) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) {
            return true;
        }
        AttributeModifier modifier = attribute.getModifier(MODIFIER_ID);
        if (bonus <= 0) {
            return modifier == null;
        }
        return modifier != null && modifier.getAmount() == bonus && modifier.getOperation() == AttributeModifier.Operation.ADDITION;
    }
}
