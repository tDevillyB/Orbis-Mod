package com.orbis.rpg.ability;

public enum AbilitySchool {
    PHYSICAL("school.orbis.physical"),
    RANGED("school.orbis.ranged"),
    ELEMENTAL("school.orbis.elemental"),
    ARCANE("school.orbis.arcane"),
    SHADOW("school.orbis.shadow"),
    HOLY("school.orbis.holy"),
    NATURE("school.orbis.nature"),
    SPIRIT("school.orbis.spirit"),
    SUMMON("school.orbis.summon");

    private final String translationKey;

    AbilitySchool(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }
}
