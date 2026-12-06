package com.orbis.rpg.character;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record CharacterData(
        boolean characterCreated,
        String originId,
        int generalLevel,
        long generalXp,
        int availableClassPoints,
        Map<String, ClassProgress> classes,
        double currentMana,
        List<String> unlockedAbilities
) {
    public static final Codec<CharacterData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("character_created", false).forGetter(CharacterData::characterCreated),
                    Codec.STRING.optionalFieldOf("origin_id", "").forGetter(CharacterData::originId),
                    Codec.INT.optionalFieldOf("general_level", 1).forGetter(CharacterData::generalLevel),
                    Codec.LONG.optionalFieldOf("general_xp", 0L).forGetter(CharacterData::generalXp),
                    Codec.INT.optionalFieldOf("available_class_points", 0).forGetter(CharacterData::availableClassPoints),
                    Codec.unboundedMap(Codec.STRING, ClassProgress.CODEC)
                            .optionalFieldOf("classes", Map.of())
                            .forGetter(CharacterData::classes),
                    Codec.DOUBLE.optionalFieldOf("current_mana", 0.0D).forGetter(CharacterData::currentMana),
                    Codec.STRING.listOf()
                            .optionalFieldOf("unlocked_abilities", List.of())
                            .forGetter(CharacterData::unlockedAbilities)
            ).apply(instance, CharacterData::new)
    );

    public static final StreamCodec<ByteBuf, CharacterData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public CharacterData {
        originId = originId == null ? "" : originId;
        generalLevel = Math.max(1, generalLevel);
        generalXp = Math.max(0L, generalXp);
        availableClassPoints = Math.max(0, availableClassPoints);
        classes = classes == null ? Map.of() : Collections.unmodifiableMap(new HashMap<>(classes));
        currentMana = Math.max(0.0D, currentMana);
        unlockedAbilities = unlockedAbilities == null ? List.of() : List.copyOf(unlockedAbilities);
    }

    public static CharacterData createDefault() {
        return new CharacterData(false, "", 1, 0L, 0, Map.of(), 0.0D, List.of());
    }

    public int getClassLevel(String classId) {
        return classes.getOrDefault(classId, ClassProgress.EMPTY).level();
    }

    public long getClassXp(String classId) {
        return classes.getOrDefault(classId, ClassProgress.EMPTY).xp();
    }

    public boolean hasClass(String classId) {
        return getClassLevel(classId) > 0;
    }

    public CharacterData withGeneralProgress(int newLevel, long newXp, int newAvailableClassPoints) {
        return new CharacterData(
                characterCreated,
                originId,
                newLevel,
                newXp,
                newAvailableClassPoints,
                classes,
                currentMana,
                unlockedAbilities
        );
    }

    public CharacterData withClassProgress(String classId, ClassProgress progress) {
        Map<String, ClassProgress> updated = new HashMap<>(classes);
        updated.put(classId, progress);
        return new CharacterData(
                characterCreated,
                originId,
                generalLevel,
                generalXp,
                availableClassPoints,
                updated,
                currentMana,
                unlockedAbilities
        );
    }

    public CharacterData withCurrentMana(double newMana) {
        return new CharacterData(
                characterCreated,
                originId,
                generalLevel,
                generalXp,
                availableClassPoints,
                classes,
                newMana,
                unlockedAbilities
        );
    }

    public CharacterData withOrigin(String newOriginId, boolean created) {
        return new CharacterData(
                created,
                newOriginId,
                generalLevel,
                generalXp,
                availableClassPoints,
                classes,
                currentMana,
                unlockedAbilities
        );
    }

    public CharacterData withUnlockedAbility(String abilityId) {
        if (unlockedAbilities.contains(abilityId)) {
            return this;
        }
        List<String> updated = new ArrayList<>(unlockedAbilities);
        updated.add(abilityId);
        return new CharacterData(
                characterCreated,
                originId,
                generalLevel,
                generalXp,
                availableClassPoints,
                classes,
                currentMana,
                updated
        );
    }
}
