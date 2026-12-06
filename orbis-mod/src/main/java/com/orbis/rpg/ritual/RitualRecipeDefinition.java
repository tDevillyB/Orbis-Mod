package com.orbis.rpg.ritual;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record RitualRecipeDefinition(
        String nameKey,
        ResourceLocation centerItem,
        List<ResourceLocation> pedestalItems,
        String requiredClassId,
        int requiredClassLevel,
        double manaCost,
        int durationTicks,
        ResourceLocation resultItem,
        int resultCount,
        long xpRewardGeneral,
        String xpRewardClassId,
        long xpRewardClassAmount
) {
    public static final Codec<RitualRecipeDefinition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("name").forGetter(RitualRecipeDefinition::nameKey),
                    ResourceLocation.CODEC.fieldOf("center_item").forGetter(RitualRecipeDefinition::centerItem),
                    ResourceLocation.CODEC.listOf().optionalFieldOf("pedestal_items", List.of())
                            .forGetter(RitualRecipeDefinition::pedestalItems),
                    Codec.STRING.optionalFieldOf("required_class", "")
                            .forGetter(RitualRecipeDefinition::requiredClassId),
                    Codec.INT.optionalFieldOf("required_class_level", 0)
                            .forGetter(RitualRecipeDefinition::requiredClassLevel),
                    Codec.DOUBLE.optionalFieldOf("mana_cost", 0.0D)
                            .forGetter(RitualRecipeDefinition::manaCost),
                    Codec.INT.optionalFieldOf("duration_ticks", 100)
                            .forGetter(RitualRecipeDefinition::durationTicks),
                    ResourceLocation.CODEC.fieldOf("result_item").forGetter(RitualRecipeDefinition::resultItem),
                    Codec.INT.optionalFieldOf("result_count", 1)
                            .forGetter(RitualRecipeDefinition::resultCount),
                    Codec.LONG.optionalFieldOf("xp_reward_general", 40L)
                            .forGetter(RitualRecipeDefinition::xpRewardGeneral),
                    Codec.STRING.optionalFieldOf("xp_reward_class", "")
                            .forGetter(RitualRecipeDefinition::xpRewardClassId),
                    Codec.LONG.optionalFieldOf("xp_reward_class_amount", 25L)
                            .forGetter(RitualRecipeDefinition::xpRewardClassAmount)
            ).apply(instance, RitualRecipeDefinition::new)
    );

    public RitualRecipeDefinition {
        pedestalItems = pedestalItems == null ? List.of() : List.copyOf(pedestalItems);
        requiredClassId = requiredClassId == null ? "" : requiredClassId;
        xpRewardClassId = xpRewardClassId == null ? "" : xpRewardClassId;
        durationTicks = Math.max(20, durationTicks);
        resultCount = Math.max(1, resultCount);
    }
}
