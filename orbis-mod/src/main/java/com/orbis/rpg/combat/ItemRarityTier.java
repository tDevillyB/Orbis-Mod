package com.orbis.rpg.combat;

import net.minecraft.ChatFormatting;

public enum ItemRarityTier {
    COMMON("rarity.orbis.common", ChatFormatting.WHITE),
    RARE("rarity.orbis.rare", ChatFormatting.AQUA),
    EPIC("rarity.orbis.epic", ChatFormatting.LIGHT_PURPLE),
    LEGENDARY("rarity.orbis.legendary", ChatFormatting.GOLD);

    private final String translationKey;
    private final ChatFormatting color;

    ItemRarityTier(String translationKey, ChatFormatting color) {
        this.translationKey = translationKey;
        this.color = color;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public ChatFormatting getColor() {
        return color;
    }
}
