package com.orbis.rpg.quest;

import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.character.OrbisAttachments;
import com.orbis.rpg.network.OrbisNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.Optional;

public final class QuestService {
    private QuestService() {
    }

    public static QuestData get(Player player) {
        return player.getData(OrbisAttachments.QUEST_DATA);
    }

    public static void sync(ServerPlayer player) {
        CharacterData charData = CharacterService.get(player);
        QuestData questData = ensureLevelProgress(player, get(player), charData.generalLevel());
        player.setData(OrbisAttachments.QUEST_DATA, questData);
        OrbisNetwork.sendQuestsSync(player, questData);
    }

    public static void onMobKilled(ServerPlayer player, EntityType<?> entityType) {
        String victimKey = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
        QuestData data = get(player);
        boolean changed = false;

        for (QuestDefinition quest : QuestRegistry.all()) {
            if (quest.type() != QuestType.KILL_MOB || data.isClaimed(quest.id())) {
                continue;
            }
            if (!"any".equals(quest.targetId()) && !quest.targetId().equals(victimKey)) {
                continue;
            }
            int current = data.getProgress(quest.id());
            if (current < quest.requiredCount()) {
                int updated = Math.min(quest.requiredCount(), current + 1);
                data = data.withProgress(quest.id(), updated);
                changed = true;
                if (updated == quest.requiredCount()) {
                    notifyReady(player, quest);
                }
            }
        }

        if (changed) {
            player.setData(OrbisAttachments.QUEST_DATA, data);
            OrbisNetwork.sendQuestsSync(player, data);
        }
    }

    public static void onRitualCompleted(ServerPlayer player, ResourceLocation resultItem) {
        String itemKey = resultItem.toString();
        QuestData data = get(player);
        boolean changed = false;

        for (QuestDefinition quest : QuestRegistry.all()) {
            if (quest.type() != QuestType.FORGE_RITUAL || data.isClaimed(quest.id())) {
                continue;
            }
            if (!"any".equals(quest.targetId()) && !quest.targetId().equals(itemKey)) {
                continue;
            }
            int current = data.getProgress(quest.id());
            if (current < quest.requiredCount()) {
                int updated = Math.min(quest.requiredCount(), current + 1);
                data = data.withProgress(quest.id(), updated);
                changed = true;
                if (updated == quest.requiredCount()) {
                    notifyReady(player, quest);
                }
            }
        }

        if (changed) {
            player.setData(OrbisAttachments.QUEST_DATA, data);
            OrbisNetwork.sendQuestsSync(player, data);
        }
    }

    public static void onGeneralLevelChanged(ServerPlayer player, int generalLevel) {
        QuestData data = get(player);
        QuestData updated = ensureLevelProgress(player, data, generalLevel);
        if (updated != data) {
            player.setData(OrbisAttachments.QUEST_DATA, updated);
            OrbisNetwork.sendQuestsSync(player, updated);
        }
    }

    private static QuestData ensureLevelProgress(ServerPlayer player, QuestData data, int generalLevel) {
        QuestData result = data;
        for (QuestDefinition quest : QuestRegistry.all()) {
            if (quest.type() != QuestType.REACH_LEVEL || result.isClaimed(quest.id())) {
                continue;
            }
            int current = result.getProgress(quest.id());
            int targetProgress = Math.min(quest.requiredCount(), generalLevel);
            if (targetProgress > current) {
                result = result.withProgress(quest.id(), targetProgress);
                if (targetProgress >= quest.requiredCount() && current < quest.requiredCount()) {
                    notifyReady(player, quest);
                }
            }
        }
        return result;
    }

    public static boolean claimQuest(ServerPlayer player, ResourceLocation questId) {
        Optional<QuestDefinition> opt = QuestRegistry.get(questId);
        if (opt.isEmpty()) {
            return false;
        }

        QuestDefinition quest = opt.get();
        QuestData data = ensureLevelProgress(player, get(player), CharacterService.get(player).generalLevel());
        if (data.isClaimed(quest.id())) {
            return false;
        }
        if (data.getProgress(quest.id()) < quest.requiredCount()) {
            return false;
        }

        QuestData updated = data.withClaimed(quest.id());
        player.setData(OrbisAttachments.QUEST_DATA, updated);
        OrbisNetwork.sendQuestsSync(player, updated);

        if (quest.rewardGeneralXp() > 0L) {
            CharacterService.grantGeneralXp(player, quest.rewardGeneralXp());
        }
        if (quest.rewardClassXp() > 0L) {
            CharacterData charData = CharacterService.get(player);
            String topClass = charData.classes().entrySet().stream()
                    .max(Map.Entry.comparingByValue((a, b) -> Integer.compare(a.level(), b.level())))
                    .map(Map.Entry::getKey)
                    .orElse("");
            if (!topClass.isEmpty()) {
                CharacterService.grantClassXp(player, topClass, quest.rewardClassXp());
            }
        }

        Item rewardItem = BuiltInRegistries.ITEM.get(quest.rewardItem());
        if (rewardItem != Items.AIR && quest.rewardCount() > 0) {
            ItemStack rewardStack = new ItemStack(rewardItem, quest.rewardCount());
            if (!player.addItem(rewardStack)) {
                player.drop(rewardStack, false);
            }
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.15F);
        player.displayClientMessage(
                Component.translatable("message.orbis.quest.claimed", Component.translatable(quest.titleKey())),
                true
        );
        return true;
    }

    private static void notifyReady(ServerPlayer player, QuestDefinition quest) {
        player.displayClientMessage(
                Component.translatable("message.orbis.quest.ready", Component.translatable(quest.titleKey())),
                true
        );
    }
}
