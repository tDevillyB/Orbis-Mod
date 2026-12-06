package com.orbis.rpg.attribute;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.ClassProgress;
import com.orbis.rpg.config.OrbisServerConfig;
import com.orbis.rpg.origin.OriginDefinition;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.rpgclass.RpgClassDefinition;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AttributeSyncService {
    private static final String ORIGIN_PREFIX = "origin/";
    private static final String CLASS_PREFIX = "class/";
    private static final String GENERAL_PREFIX = "general/";

    private AttributeSyncService() {
    }

    public static void recalculate(ServerPlayer player, CharacterData data) {
        clearOrbisModifiers(player);

        applyGeneralScaling(player, data.generalLevel());

        if (!data.originId().isEmpty()) {
            ResourceLocation originKey = ResourceLocation.tryParse(data.originId());
            if (originKey != null) {
                Registry<OriginDefinition> originRegistry =
                        player.registryAccess().registryOrThrow(OrbisRegistries.ORIGIN_REGISTRY_KEY);
                OriginDefinition origin = originRegistry.get(originKey);
                if (origin != null) {
                    for (int i = 0; i < origin.bonuses().size(); i++) {
                        AttributeBonus bonus = origin.bonuses().get(i);
                        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                                OrbisMod.MOD_ID,
                                ORIGIN_PREFIX + sanitizePath(originKey) + "/" + i
                        );
                        applyModifier(player, bonus.attributeId(), modifierId, bonus.amount(), bonus.operation());
                    }
                }
            }
        }

        Registry<RpgClassDefinition> classRegistry =
                player.registryAccess().registryOrThrow(OrbisRegistries.CLASS_REGISTRY_KEY);

        for (Map.Entry<String, ClassProgress> entry : data.classes().entrySet()) {
            int classLevel = entry.getValue().level();
            if (classLevel <= 0) {
                continue;
            }

            ResourceLocation classKey = ResourceLocation.tryParse(entry.getKey());
            if (classKey == null) {
                continue;
            }

            RpgClassDefinition classDef = classRegistry.get(classKey);
            if (classDef == null) {
                continue;
            }

            String safeClass = sanitizePath(classKey);

            for (int i = 0; i < classDef.unlockBonuses().size(); i++) {
                AttributeBonus bonus = classDef.unlockBonuses().get(i);
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        OrbisMod.MOD_ID,
                        CLASS_PREFIX + safeClass + "/unlock_" + i
                );
                applyModifier(player, bonus.attributeId(), modifierId, bonus.amount(), bonus.operation());
            }

            for (int i = 0; i < classDef.perLevelBonuses().size(); i++) {
                AttributeBonus bonus = classDef.perLevelBonuses().get(i);
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        OrbisMod.MOD_ID,
                        CLASS_PREFIX + safeClass + "/level_" + i
                );
                applyModifier(
                        player,
                        bonus.attributeId(),
                        modifierId,
                        bonus.amount() * classLevel,
                        bonus.operation()
                );
            }
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void applyGeneralScaling(ServerPlayer player, int generalLevel) {
        int extraLevels = Math.max(0, generalLevel - 1);
        if (extraLevels == 0) {
            return;
        }

        double healthPerLevel = OrbisServerConfig.INSTANCE.generalHealthPerLevel.get();
        if (healthPerLevel != 0.0D) {
            applyModifier(
                    player,
                    Attributes.MAX_HEALTH,
                    ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, GENERAL_PREFIX + "max_health"),
                    healthPerLevel * extraLevels,
                    AttributeModifier.Operation.ADD_VALUE
            );
        }

        double armorPerLevel = OrbisServerConfig.INSTANCE.generalArmorPerLevel.get();
        if (armorPerLevel != 0.0D) {
            applyModifier(
                    player,
                    Attributes.ARMOR,
                    ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, GENERAL_PREFIX + "armor"),
                    armorPerLevel * extraLevels,
                    AttributeModifier.Operation.ADD_VALUE
            );
        }
    }

    private static void clearOrbisModifiers(ServerPlayer player) {
        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder -> {
            AttributeInstance instance = player.getAttribute(holder);
            if (instance == null) {
                return;
            }
            List<ResourceLocation> toRemove = new ArrayList<>();
            for (AttributeModifier modifier : instance.getModifiers()) {
                ResourceLocation id = modifier.id();
                if (OrbisMod.MOD_ID.equals(id.getNamespace()) && isOrbisManagedPath(id.getPath())) {
                    toRemove.add(id);
                }
            }
            for (ResourceLocation id : toRemove) {
                instance.removeModifier(id);
            }
        });
    }

    private static boolean isOrbisManagedPath(String path) {
        return path.startsWith(ORIGIN_PREFIX) || path.startsWith(CLASS_PREFIX) || path.startsWith(GENERAL_PREFIX);
    }

    private static void applyModifier(
            ServerPlayer player,
            ResourceLocation attributeId,
            ResourceLocation modifierId,
            double amount,
            AttributeModifier.Operation operation
    ) {
        if (amount == 0.0D) {
            return;
        }
        BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).ifPresent(holder ->
                applyModifier(player, holder, modifierId, amount, operation)
        );
    }

    private static void applyModifier(
            ServerPlayer player,
            Holder<Attribute> attribute,
            ResourceLocation modifierId,
            double amount,
            AttributeModifier.Operation operation
    ) {
        if (amount == 0.0D) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.addOrReplacePermanentModifier(new AttributeModifier(modifierId, amount, operation));
        }
    }

    private static String sanitizePath(ResourceLocation id) {
        return id.getNamespace() + "_" + id.getPath().replace('/', '_');
    }
}
