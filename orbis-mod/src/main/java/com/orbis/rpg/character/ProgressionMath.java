package com.orbis.rpg.character;

import com.orbis.rpg.config.OrbisServerConfig;

public final class ProgressionMath {
    private ProgressionMath() {
    }

    public static long getRequiredGeneralXp(int currentLevel) {
        int safeLevel = Math.max(1, currentLevel);
        int base = OrbisServerConfig.INSTANCE.baseXpRequirement.get();
        double growth = OrbisServerConfig.INSTANCE.xpGrowthFactor.get();
        return Math.max(1L, Math.round(base * Math.pow(growth, safeLevel - 1)));
    }

    public static long getRequiredClassXp(int currentClassLevel) {
        int safeLevel = Math.max(0, currentClassLevel);
        int base = OrbisServerConfig.INSTANCE.baseXpRequirement.get();
        double growth = OrbisServerConfig.INSTANCE.xpGrowthFactor.get();
        return Math.max(1L, Math.round(base * Math.pow(growth, safeLevel)));
    }
}
