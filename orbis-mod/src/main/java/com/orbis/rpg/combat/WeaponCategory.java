package com.orbis.rpg.combat;

public enum WeaponCategory {
    PHYSICAL("category.orbis.physical"),
    MAGIC("category.orbis.magic"),
    RANGED("category.orbis.ranged"),
    SUMMON("category.orbis.summon");

    private final String translationKey;

    WeaponCategory(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }
}
