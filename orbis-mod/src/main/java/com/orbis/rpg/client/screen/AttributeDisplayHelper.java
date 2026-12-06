package com.orbis.rpg.client.screen;

import com.orbis.rpg.attribute.AttributeBonus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public final class AttributeDisplayHelper {
    private AttributeDisplayHelper() {
    }

    public static Component formatBonus(AttributeBonus bonus) {
        String attrName = BuiltInRegistries.ATTRIBUTE.getHolder(bonus.attributeId())
                .map(holder -> Component.translatable(holder.value().getDescriptionId()).getString())
                .orElse(bonus.attributeId().getPath());

        String sign = bonus.amount() >= 0.0D ? "+" : "";
        String valueText = switch (bonus.operation()) {
            case ADD_VALUE -> sign + formatNumber(bonus.amount());
            case ADD_MULTIPLIED_BASE, ADD_MULTIPLIED_TOTAL -> sign + Math.round(bonus.amount() * 100.0D) + "%";
        };
        return Component.literal(valueText + " " + attrName);
    }

    public static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.005D) {
            return String.valueOf(Math.round(value));
        }
        return String.format("%.2f", value);
    }
}
