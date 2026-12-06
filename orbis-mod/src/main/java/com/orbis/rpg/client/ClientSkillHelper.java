package com.orbis.rpg.client;

import com.orbis.rpg.ability.AbilityDefinition;
import com.orbis.rpg.ability.AbilityRegistry;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.combat.RpgWeaponData;
import com.orbis.rpg.item.OrbisDataComponents;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public final class ClientSkillHelper {
    private ClientSkillHelper() {
    }

    public static Optional<AbilityDefinition> resolvePrimaryAbility(Player player) {
        if (player != null) {
            RpgWeaponData weaponData = player.getMainHandItem().get(OrbisDataComponents.RPG_WEAPON.get());
            if (weaponData != null && !weaponData.boundAbilityId().isEmpty()) {
                Optional<AbilityDefinition> bound = AbilityRegistry.get(weaponData.boundAbilityId());
                if (bound.isPresent()) {
                    return bound;
                }
            }
        }

        CharacterData data = ClientCharacterCache.get();
        if (data.hasClass("orbis:summoner")) {
            return Optional.of(AbilityRegistry.SUMMON_WISP);
        }
        if (data.hasClass("orbis:mage")) {
            return Optional.of(AbilityRegistry.ARCANE_BOLT);
        }
        if (data.hasClass("orbis:archer")) {
            return Optional.of(AbilityRegistry.PIERCING_VOLLEY);
        }
        if (data.hasClass("orbis:warrior")) {
            return Optional.of(AbilityRegistry.CLEAVE);
        }
        return Optional.empty();
    }

    public static Optional<AbilityDefinition> resolveSecondaryAbility(Player player) {
        CharacterData data = ClientCharacterCache.get();
        Optional<AbilityDefinition> primary = resolvePrimaryAbility(player);
        if (data.hasClass("orbis:summoner") && !primary.map(a -> a.id().equals(AbilityRegistry.SUMMON_SENTINEL.id())).orElse(false)) {
            return Optional.of(AbilityRegistry.SUMMON_SENTINEL);
        }
        if (data.getClassLevel("orbis:mage") >= 3) {
            return Optional.of(AbilityRegistry.FLAME_NOVA);
        }
        if (data.hasClass("orbis:warrior") && !primary.map(a -> a.id().equals(AbilityRegistry.CLEAVE.id())).orElse(false)) {
            return Optional.of(AbilityRegistry.CLEAVE);
        }
        if (data.hasClass("orbis:archer") && !primary.map(a -> a.id().equals(AbilityRegistry.PIERCING_VOLLEY.id())).orElse(false)) {
            return Optional.of(AbilityRegistry.PIERCING_VOLLEY);
        }
        return Optional.empty();
    }
}
