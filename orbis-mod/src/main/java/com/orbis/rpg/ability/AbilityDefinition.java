package com.orbis.rpg.ability;

import net.minecraft.resources.ResourceLocation;

public record AbilityDefinition(
        ResourceLocation id,
        String nameKey,
        String descriptionKey,
        AbilitySchool school,
        String requiredClassId,
        int requiredClassLevel,
        double manaCost,
        int cooldownTicks,
        double basePower
) {
}
