package com.orbis.rpg.character;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.attribute.AttributeSyncService;
import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.config.OrbisServerConfig;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.origin.OriginDefinition;
import com.orbis.rpg.quest.QuestData;
import com.orbis.rpg.quest.QuestService;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.rpgclass.RpgClassDefinition;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class CharacterService {
    private CharacterService() {
    }

    public static CharacterData get(Player player) {
        return player.getData(OrbisAttachments.CHARACTER_DATA);
    }

    public static double getMaxMana(Player player) {
        return Math.max(0.0D, player.getAttributeValue(OrbisAttributes.MAX_MANA));
    }

    public static double getOriginXpMultiplier(ServerPlayer player) {
        CharacterData data = get(player);
        if (data.originId().isEmpty()) {
            return 1.0D;
        }
        ResourceLocation originKey = ResourceLocation.tryParse(data.originId());
        if (originKey == null) {
            return 1.0D;
        }
        Registry<OriginDefinition> registry =
                player.registryAccess().registryOrThrow(OrbisRegistries.ORIGIN_REGISTRY_KEY);
        OriginDefinition origin = registry.get(originKey);
        return origin == null ? 1.0D : origin.xpMultiplier();
    }

    public static CharacterData saveAndSyncFull(ServerPlayer player, CharacterData data) {
        AttributeSyncService.recalculate(player, data);
        CharacterData clamped = clampMana(player, data);
        player.setData(OrbisAttachments.CHARACTER_DATA, clamped);
        OrbisNetwork.sendFullSync(player, clamped);
        return clamped;
    }

    public static void syncFull(ServerPlayer player) {
        CharacterData current = get(player);
        AttributeSyncService.recalculate(player, current);
        CharacterData clamped = clampMana(player, current);
        player.setData(OrbisAttachments.CHARACTER_DATA, clamped);
        OrbisNetwork.sendFullSync(player, clamped);
    }

    public static boolean createCharacter(ServerPlayer player, ResourceLocation originId, ResourceLocation startingClassId) {
        CharacterData current = get(player);
        if (current.characterCreated()) {
            return false;
        }

        Registry<OriginDefinition> originRegistry =
                player.registryAccess().registryOrThrow(OrbisRegistries.ORIGIN_REGISTRY_KEY);
        Registry<RpgClassDefinition> classRegistry =
                player.registryAccess().registryOrThrow(OrbisRegistries.CLASS_REGISTRY_KEY);

        if (!originRegistry.containsKey(originId)) {
            return false;
        }

        RpgClassDefinition classDef = classRegistry.get(startingClassId);
        if (classDef == null || !classDef.starterAvailable()) {
            return false;
        }

        CharacterData created = current
                .withOrigin(originId.toString(), true)
                .withClassProgress(startingClassId.toString(), new ClassProgress(1, 0L));

        AttributeSyncService.recalculate(player, created);
        double maxMana = getMaxMana(player);
        if (maxMana > 0.0D) {
            created = created.withCurrentMana(maxMana);
        }

        player.setData(OrbisAttachments.CHARACTER_DATA, created);
        OrbisNetwork.sendFullSync(player, created);
        return true;
    }

    public static boolean investClassPoint(ServerPlayer player, ResourceLocation classId) {
        CharacterData current = get(player);
        if (!current.characterCreated() || current.availableClassPoints() <= 0) {
            return false;
        }

        Registry<RpgClassDefinition> classRegistry =
                player.registryAccess().registryOrThrow(OrbisRegistries.CLASS_REGISTRY_KEY);
        if (!classRegistry.containsKey(classId)) {
            return false;
        }

        String key = classId.toString();
        ClassProgress existing = current.classes().getOrDefault(key, ClassProgress.EMPTY);
        boolean unlockingManaClass = existing.level() == 0;

        CharacterData updated = current
                .withGeneralProgress(current.generalLevel(), current.generalXp(), current.availableClassPoints() - 1)
                .withClassProgress(key, new ClassProgress(existing.level() + 1, existing.xp()));

        AttributeSyncService.recalculate(player, updated);
        if (unlockingManaClass && updated.currentMana() == 0.0D && getMaxMana(player) > 0.0D) {
            updated = updated.withCurrentMana(getMaxMana(player));
        } else {
            updated = clampMana(player, updated);
        }

        player.setData(OrbisAttachments.CHARACTER_DATA, updated);
        OrbisNetwork.sendFullSync(player, updated);
        return true;
    }

    public static CharacterData grantGeneralXp(ServerPlayer player, long amount) {
        if (amount <= 0L) {
            return get(player);
        }

        CharacterData current = get(player);
        int level = current.generalLevel();
        long xp = current.generalXp() + amount;
        int classPoints = current.availableClassPoints();
        int pointsPerLevel = OrbisServerConfig.INSTANCE.classPointsPerGeneralLevel.get();

        while (xp >= ProgressionMath.getRequiredGeneralXp(level)) {
            xp -= ProgressionMath.getRequiredGeneralXp(level);
            level++;
            classPoints += pointsPerLevel;
        }

        CharacterData updated = saveAndSyncFull(player, current.withGeneralProgress(level, xp, classPoints));
        QuestService.onGeneralLevelChanged(player, updated.generalLevel());
        return updated;
    }

    public static CharacterData grantClassXp(ServerPlayer player, String rawClassId, long amount) {
        if (amount <= 0L || rawClassId == null || rawClassId.isBlank()) {
            return get(player);
        }

        String classId = normalizeId(rawClassId);
        CharacterData current = get(player);
        ClassProgress progress = current.classes().getOrDefault(classId, ClassProgress.EMPTY);
        int classLevel = progress.level();
        long classXp = progress.xp() + amount;

        while (classXp >= ProgressionMath.getRequiredClassXp(classLevel)) {
            classXp -= ProgressionMath.getRequiredClassXp(classLevel);
            classLevel++;
        }

        return saveAndSyncFull(player, current.withClassProgress(classId, new ClassProgress(classLevel, classXp)));
    }

    public static CharacterData setCurrentMana(ServerPlayer player, double mana) {
        CharacterData current = get(player);
        double clampedMana = Math.max(0.0D, Math.min(mana, getMaxMana(player)));
        CharacterData updated = current.withCurrentMana(clampedMana);
        player.setData(OrbisAttachments.CHARACTER_DATA, updated);
        OrbisNetwork.sendManaSync(player, clampedMana);
        return updated;
    }

    public static void applyDeathPenalty(ServerPlayer player) {
        double ratio = OrbisServerConfig.INSTANCE.deathXpLossRatio.get();
        if (ratio <= 0.0D) {
            return;
        }

        CharacterData current = get(player);
        long lostXp = (long) Math.floor(current.generalXp() * ratio);
        if (lostXp <= 0L) {
            return;
        }

        long remainingXp = Math.max(0L, current.generalXp() - lostXp);
        CharacterData updated = current.withGeneralProgress(
                current.generalLevel(),
                remainingXp,
                current.availableClassPoints()
        );
        player.setData(OrbisAttachments.CHARACTER_DATA, updated);
    }

    public static CharacterData reset(ServerPlayer player) {
        player.setData(OrbisAttachments.QUEST_DATA, QuestData.createDefault());
        QuestService.sync(player);
        return saveAndSyncFull(player, CharacterData.createDefault());
    }

    private static CharacterData clampMana(Player player, CharacterData data) {
        double maxMana = getMaxMana(player);
        double clampedMana = Math.max(0.0D, Math.min(data.currentMana(), maxMana));
        if (Double.compare(clampedMana, data.currentMana()) == 0) {
            return data;
        }
        return data.withCurrentMana(clampedMana);
    }

    private static String normalizeId(String rawId) {
        String trimmed = rawId.trim().toLowerCase();
        return trimmed.contains(":") ? trimmed : OrbisMod.MOD_ID + ":" + trimmed;
    }
}
