package com.putzwirk.deathless_hearts;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.UUID;

public final class BonusHealth {
    private static final double LEGACY_BASE_HEALTH = 20.0;
    private static final double BASE_TOLERANCE = 1.0E-6;
    private static final UUID MODIFIER_ID = UUID.fromString("6f0d2b5e-3c17-4b8a-9f4d-0f4c9f5e2a11");
    private static final String MODIFIER_NAME = "deathless_hearts:bonus_health";
    private static final int OPERATION_ADDITION = 0;

    private BonusHealth() {
    }

    public static void migrateLegacyBase(EntityPlayerMP player, int bonus) {
        if (bonus <= 0) {
            return;
        }
        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (attribute != null && Math.abs(attribute.getBaseValue() - (LEGACY_BASE_HEALTH + bonus)) < BASE_TOLERANCE) {
            attribute.setBaseValue(LEGACY_BASE_HEALTH);
        }
    }

    public static void apply(EntityPlayerMP player, int bonus) {
        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.removeModifier(MODIFIER_ID);
            if (bonus > 0) {
                AttributeModifier modifier = new AttributeModifier(MODIFIER_ID, MODIFIER_NAME, bonus, OPERATION_ADDITION).setSaved(false);
                attribute.applyModifier(modifier);
            }
        }
        float maxHealth = player.getMaxHealth();
        if (player.getHealth() > maxHealth) {
            player.setHealth(maxHealth);
        }
    }

    public static boolean matches(EntityPlayerMP player, int bonus) {
        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (attribute == null) {
            return true;
        }
        AttributeModifier modifier = attribute.getModifier(MODIFIER_ID);
        if (bonus <= 0) {
            return modifier == null;
        }
        return modifier != null && modifier.getAmount() == bonus && modifier.getOperation() == OPERATION_ADDITION;
    }
}
