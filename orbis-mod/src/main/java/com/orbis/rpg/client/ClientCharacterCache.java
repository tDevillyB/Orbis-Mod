package com.orbis.rpg.client;

import com.orbis.rpg.character.CharacterData;

/**
 * Client-side read-only cache updated strictly by server-authoritative payloads.
 */
public final class ClientCharacterCache {
    private static CharacterData current = CharacterData.createDefault();

    private ClientCharacterCache() {
    }

    public static CharacterData get() {
        return current;
    }

    public static void updateFull(CharacterData data) {
        current = data == null ? CharacterData.createDefault() : data;
    }

    public static void updateMana(double mana) {
        current = current.withCurrentMana(mana);
    }

    public static void clear() {
        current = CharacterData.createDefault();
    }
}
