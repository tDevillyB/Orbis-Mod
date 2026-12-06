package com.orbis.rpg.ability;

import com.orbis.rpg.OrbisMod;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class AbilityRegistry {
    private static final Map<ResourceLocation, AbilityDefinition> ABILITIES = new LinkedHashMap<>();

    public static final AbilityDefinition CLEAVE = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "cleave"),
            "ability.orbis.cleave",
            "ability.orbis.cleave.desc",
            AbilitySchool.PHYSICAL,
            "orbis:warrior",
            1,
            0.0D,
            100,
            6.0D
    ));

    public static final AbilityDefinition PIERCING_VOLLEY = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "piercing_volley"),
            "ability.orbis.piercing_volley",
            "ability.orbis.piercing_volley.desc",
            AbilitySchool.RANGED,
            "orbis:archer",
            1,
            0.0D,
            80,
            4.0D
    ));

    public static final AbilityDefinition ARCANE_BOLT = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "arcane_bolt"),
            "ability.orbis.arcane_bolt",
            "ability.orbis.arcane_bolt.desc",
            AbilitySchool.ARCANE,
            "orbis:mage",
            1,
            15.0D,
            30,
            7.0D
    ));

    public static final AbilityDefinition FLAME_NOVA = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "flame_nova"),
            "ability.orbis.flame_nova",
            "ability.orbis.flame_nova.desc",
            AbilitySchool.ELEMENTAL,
            "orbis:mage",
            3,
            30.0D,
            160,
            10.0D
    ));

    public static final AbilityDefinition SUMMON_WISP = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "summon_wisp"),
            "ability.orbis.summon_wisp",
            "ability.orbis.summon_wisp.desc",
            AbilitySchool.SUMMON,
            "orbis:summoner|orbis:mage",
            1,
            20.0D,
            80,
            4.5D
    ));

    public static final AbilityDefinition SUMMON_SENTINEL = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "summon_sentinel"),
            "ability.orbis.summon_sentinel",
            "ability.orbis.summon_sentinel.desc",
            AbilitySchool.SUMMON,
            "orbis:summoner|orbis:mage",
            1,
            35.0D,
            160,
            7.0D
    ));

    public static final AbilityDefinition RUNE_SLASH = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "rune_slash"),
            "ability.orbis.rune_slash",
            "ability.orbis.rune_slash.desc",
            AbilitySchool.ARCANE,
            "orbis:warrior|orbis:mage",
            2,
            20.0D,
            90,
            8.0D
    ));

    public static final AbilityDefinition SEISMIC_SLAM = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "seismic_slam"),
            "ability.orbis.seismic_slam",
            "ability.orbis.seismic_slam.desc",
            AbilitySchool.PHYSICAL,
            "orbis:warrior",
            3,
            15.0D,
            120,
            11.0D
    ));

    public static final AbilityDefinition VOID_CATACLYSM = register(new AbilityDefinition(
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "void_cataclysm"),
            "ability.orbis.void_cataclysm",
            "ability.orbis.void_cataclysm.desc",
            AbilitySchool.SHADOW,
            "orbis:mage|orbis:summoner",
            4,
            45.0D,
            180,
            14.0D
    ));

    private AbilityRegistry() {
    }

    private static AbilityDefinition register(AbilityDefinition definition) {
        ABILITIES.put(definition.id(), definition);
        return definition;
    }

    public static Optional<AbilityDefinition> get(ResourceLocation id) {
        return Optional.ofNullable(ABILITIES.get(id));
    }

    public static Optional<AbilityDefinition> get(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return Optional.empty();
        }
        ResourceLocation parsed = ResourceLocation.tryParse(rawId);
        return parsed == null ? Optional.empty() : get(parsed);
    }

    public static Collection<AbilityDefinition> all() {
        return Collections.unmodifiableCollection(ABILITIES.values());
    }
}
