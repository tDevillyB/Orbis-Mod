package com.orbis.rpg.rpgclass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.orbis.rpg.attribute.AttributeBonus;

import java.util.List;

public record RpgClassDefinition(
        String displayNameKey,
        String descriptionKey,
        int accentColor,
        boolean starterAvailable,
        List<AttributeBonus> unlockBonuses,
        List<AttributeBonus> perLevelBonuses
) {
    public static final Codec<RpgClassDefinition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("display_name").forGetter(RpgClassDefinition::displayNameKey),
                    Codec.STRING.fieldOf("description").forGetter(RpgClassDefinition::descriptionKey),
                    Codec.INT.optionalFieldOf("accent_color", 0xFF7FA6EE).forGetter(RpgClassDefinition::accentColor),
                    Codec.BOOL.optionalFieldOf("starter_available", true).forGetter(RpgClassDefinition::starterAvailable),
                    AttributeBonus.CODEC.listOf().optionalFieldOf("unlock_bonuses", List.of())
                            .forGetter(RpgClassDefinition::unlockBonuses),
                    AttributeBonus.CODEC.listOf().optionalFieldOf("per_level_bonuses", List.of())
                            .forGetter(RpgClassDefinition::perLevelBonuses)
            ).apply(instance, RpgClassDefinition::new)
    );

    public RpgClassDefinition {
        unlockBonuses = unlockBonuses == null ? List.of() : List.copyOf(unlockBonuses);
        perLevelBonuses = perLevelBonuses == null ? List.of() : List.copyOf(perLevelBonuses);
    }
}
