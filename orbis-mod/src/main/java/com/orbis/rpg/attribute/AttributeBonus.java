package com.orbis.rpg.attribute;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Locale;

public record AttributeBonus(
        ResourceLocation attributeId,
        double amount,
        AttributeModifier.Operation operation
) {
    private static final Codec<AttributeModifier.Operation> OPERATION_CODEC = Codec.STRING.comapFlatMap(
            raw -> switch (raw.trim().toLowerCase(Locale.ROOT)) {
                case "add_value" -> DataResult.success(AttributeModifier.Operation.ADD_VALUE);
                case "add_multiplied_base" -> DataResult.success(AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                case "add_multiplied_total" -> DataResult.success(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                default -> DataResult.error(() -> "Unknown attribute modifier operation: " + raw);
            },
            op -> switch (op) {
                case ADD_VALUE -> "add_value";
                case ADD_MULTIPLIED_BASE -> "add_multiplied_base";
                case ADD_MULTIPLIED_TOTAL -> "add_multiplied_total";
            }
    );

    public static final Codec<AttributeBonus> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("attribute").forGetter(AttributeBonus::attributeId),
                    Codec.DOUBLE.fieldOf("amount").forGetter(AttributeBonus::amount),
                    OPERATION_CODEC.optionalFieldOf("operation", AttributeModifier.Operation.ADD_VALUE)
                            .forGetter(AttributeBonus::operation)
            ).apply(instance, AttributeBonus::new)
    );
}
