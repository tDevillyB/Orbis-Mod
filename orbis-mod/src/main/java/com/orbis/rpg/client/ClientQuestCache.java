package com.orbis.rpg.client;

import com.orbis.rpg.quest.QuestData;

public final class ClientQuestCache {
    private static QuestData currentData = QuestData.createDefault();

    private ClientQuestCache() {
    }

    public static QuestData get() {
        return currentData;
    }

    public static void update(QuestData data) {
        currentData = data == null ? QuestData.createDefault() : data;
    }

    public static void clear() {
        currentData = QuestData.createDefault();
    }
}
