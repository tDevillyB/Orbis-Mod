package com.orbis.rpg.quest;

import com.orbis.rpg.OrbisMod;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class QuestRegistry {
    private static final Map<ResourceLocation, QuestDefinition> QUESTS = new LinkedHashMap<>();

    public static final QuestDefinition FIRST_BLOOD = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "first_blood"),
            "quest.orbis.first_blood.title",
            "quest.orbis.first_blood.desc",
            QuestType.KILL_MOB,
            "any",
            5,
            60L,
            30L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "arcane_core"),
            1
    ));

    public static final QuestDefinition SHADOW_HUNT = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "shadow_hunt"),
            "quest.orbis.shadow_hunt.title",
            "quest.orbis.shadow_hunt.desc",
            QuestType.KILL_MOB,
            "orbis:shadow_stalker",
            4,
            110L,
            55L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "tome_of_wisdom"),
            1
    ));

    public static final QuestDefinition RITUAL_INITIATE = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "ritual_initiate"),
            "quest.orbis.ritual_initiate.title",
            "quest.orbis.ritual_initiate.desc",
            QuestType.FORGE_RITUAL,
            "any",
            1,
            100L,
            50L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "runic_shard"),
            4
    ));

    public static final QuestDefinition GOLEM_BREAKER = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "golem_breaker"),
            "quest.orbis.golem_breaker.title",
            "quest.orbis.golem_breaker.desc",
            QuestType.KILL_MOB,
            "orbis:runic_golem",
            3,
            160L,
            80L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "archon_sigil"),
            1
    ));

    public static final QuestDefinition HEROIC_ASCENSION = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "heroic_ascension"),
            "quest.orbis.heroic_ascension.title",
            "quest.orbis.heroic_ascension.desc",
            QuestType.REACH_LEVEL,
            "general",
            5,
            180L,
            90L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "tome_of_wisdom"),
            2
    ));

    public static final QuestDefinition SLAY_ARCHON = register(new QuestDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "slay_archon"),
            "quest.orbis.slay_archon.title",
            "quest.orbis.slay_archon.desc",
            QuestType.KILL_MOB,
            "orbis:archon_boss",
            1,
            500L,
            250L,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "archon_heart"),
            1
    ));

    private QuestRegistry() {
    }

    private static QuestDefinition register(QuestDefinition quest) {
        QUESTS.put(quest.id(), quest);
        return quest;
    }

    public static Optional<QuestDefinition> get(ResourceLocation id) {
        return Optional.ofNullable(QUESTS.get(id));
    }

    public static Collection<QuestDefinition> all() {
        return Collections.unmodifiableCollection(QUESTS.values());
    }
}
