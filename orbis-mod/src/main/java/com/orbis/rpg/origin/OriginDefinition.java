package com.orbis.rpg.origin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.orbis.rpg.attribute.AttributeBonus;

import java.util.List;

public record OriginDefinition(
        String displayNameKey,
        String descriptionKey,
        int accentColor,
        double xpMultiplier,
        List<AttributeBonus> bonuses
) {
    public static final Codec<OriginDefinition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("display_name").forGetter(OriginDefinition::displayNameKey),
                    Codec.STRING.fieldOf("description").forGetter(OriginDefinition::descriptionKey),
                    Codec.INT.optionalFieldOf("accent_color", 0xFFD4AF37).forGetter(OriginDefinition::accentColor),
                    Codec.DOUBLE.optionalFieldOf("xp_multiplier", 1.0D).forGetter(OriginDefinition::xpMultiplier),
                    AttributeBonus.CODEC.listOf().optionalFieldOf("bonuses", List.of()).forGetter(OriginDefinition::bonuses)
            ).apply(instance, OriginDefinition::new)
    );

    public OriginDefinition {
        xpMultiplier = Math.max(0.1D, xpMultiplier);
        bonuses = bonuses == null ? List.of() : List.copyOf(bonuses);
    }
}
