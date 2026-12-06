package com.orbis.rpg.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class OrbisServerConfig {
    public static final OrbisServerConfig INSTANCE;
    public static final ModConfigSpec SPEC;

    static {
        Pair<OrbisServerConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(OrbisServerConfig::new);
        INSTANCE = pair.getLeft();
        SPEC = pair.getRight();
    }

    public final ModConfigSpec.DoubleValue deathXpLossRatio;
    public final ModConfigSpec.IntValue baseXpRequirement;
    public final ModConfigSpec.DoubleValue xpGrowthFactor;
    public final ModConfigSpec.IntValue classPointsPerGeneralLevel;
    public final ModConfigSpec.DoubleValue generalHealthPerLevel;
    public final ModConfigSpec.DoubleValue generalArmorPerLevel;
    public final ModConfigSpec.DoubleValue killXpPerMaxHealth;
    public final ModConfigSpec.DoubleValue classXpShareRatio;
    public final ModConfigSpec.DoubleValue baseManaRegenPerSecond;

    private OrbisServerConfig(ModConfigSpec.Builder builder) {
        builder.push("progression");

        deathXpLossRatio = builder
                .comment("Fraction of current general level XP lost on death (0.0 = no loss, 0.25 = 25% of current level XP). Levels and classes are never lost.")
                .defineInRange("deathXpLossRatio", 0.0D, 0.0D, 1.0D);

        baseXpRequirement = builder
                .comment("Base XP required to advance from level 1 to level 2.")
                .defineInRange("baseXpRequirement", 100, 10, 100_000);

        xpGrowthFactor = builder
                .comment("Exponential multiplier applied to XP requirements per level.")
                .defineInRange("xpGrowthFactor", 1.25D, 1.0D, 5.0D);

        classPointsPerGeneralLevel = builder
                .comment("Class points granted each time the player gains a general character level.")
                .defineInRange("classPointsPerGeneralLevel", 1, 0, 20);

        generalHealthPerLevel = builder
                .comment("Max health bonus granted per general character level above 1.")
                .defineInRange("generalHealthPerLevel", 1.0D, 0.0D, 100.0D);

        generalArmorPerLevel = builder
                .comment("Armor bonus granted per general character level above 1.")
                .defineInRange("generalArmorPerLevel", 0.25D, 0.0D, 20.0D);

        killXpPerMaxHealth = builder
                .comment("General XP gained per point of max health of a defeated mob.")
                .defineInRange("killXpPerMaxHealth", 1.5D, 0.0D, 100.0D);

        classXpShareRatio = builder
                .comment("Fraction of combat XP also awarded to the active combat style's unlocked class.")
                .defineInRange("classXpShareRatio", 0.6D, 0.0D, 2.0D);

        builder.pop();

        builder.push("magic");

        baseManaRegenPerSecond = builder
                .comment("Fallback mana regeneration per second when a player has unlocked mana.")
                .defineInRange("baseManaRegenPerSecond", 2.0D, 0.0D, 1_000.0D);

        builder.pop();
    }
}
