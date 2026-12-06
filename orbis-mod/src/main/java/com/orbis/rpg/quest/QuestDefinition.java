package com.orbis.rpg.quest;

import net.minecraft.resources.ResourceLocation;

public record QuestDefinition(
        ResourceLocation id,
        String titleKey,
        String descriptionKey,
        QuestType type,
        String targetId,
        int requiredCount,
        long rewardGeneralXp,
        long rewardClassXp,
        ResourceLocation rewardItem,
        int rewardCount
) {
}
