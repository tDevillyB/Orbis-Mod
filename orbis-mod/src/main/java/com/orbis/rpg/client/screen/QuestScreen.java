package com.orbis.rpg.client.screen;

import com.orbis.rpg.client.ClientQuestCache;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.network.payload.ClaimQuestC2S;
import com.orbis.rpg.quest.QuestData;
import com.orbis.rpg.quest.QuestDefinition;
import com.orbis.rpg.quest.QuestRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public class QuestScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 266;

    private final Screen parent;
    private QuestData lastData;

    public QuestScreen(Screen parent) {
        super(Component.translatable("screen.orbis.quests.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        QuestData data = ClientQuestCache.get();
        this.lastData = data;

        int panelLeft = (this.width - PANEL_WIDTH) / 2;
        int panelTop = (this.height - PANEL_HEIGHT) / 2;

        int rowY = panelTop + 30;
        for (QuestDefinition quest : QuestRegistry.all()) {
            int progress = Math.min(quest.requiredCount(), data.getProgress(quest.id()));
            boolean completed = progress >= quest.requiredCount();
            boolean claimed = data.isClaimed(quest.id());

            Component btnLabel = claimed
                    ? Component.translatable("screen.orbis.quests.claimed")
                    : Component.translatable("screen.orbis.quests.claim");

            Button claimBtn = Button.builder(
                            btnLabel,
                            btn -> OrbisNetwork.sendToServer(new ClaimQuestC2S(quest.id()))
                    )
                    .bounds(panelLeft + PANEL_WIDTH - 84, rowY + 6, 70, 18)
                    .build();
            claimBtn.active = completed && !claimed;
            this.addRenderableWidget(claimBtn);

            rowY += 34;
        }

        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.back"), btn -> {
                            if (this.minecraft != null) {
                                this.minecraft.setScreen(this.parent);
                            } else {
                                this.onClose();
                            }
                        })
                        .bounds(panelLeft + PANEL_WIDTH - 94, panelTop + PANEL_HEIGHT - 26, 80, 18)
                        .build()
        );
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lastData != ClientQuestCache.get()) {
            this.rebuildWidgets();
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int panelLeft = (this.width - PANEL_WIDTH) / 2;
        int panelTop = (this.height - PANEL_HEIGHT) / 2;

        guiGraphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xEE14131A);
        guiGraphics.renderOutline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFFD4AF37);

        guiGraphics.drawString(this.font, this.title, panelLeft + 14, panelTop + 10, 0xFFF3E2B3, false);

        QuestData data = ClientQuestCache.get();
        int rowY = panelTop + 30;
        for (QuestDefinition quest : QuestRegistry.all()) {
            guiGraphics.fill(panelLeft + 12, rowY, panelLeft + PANEL_WIDTH - 12, rowY + 30, 0x881C1B24);

            int progress = Math.min(quest.requiredCount(), data.getProgress(quest.id()));
            boolean completed = progress >= quest.requiredCount();
            boolean claimed = data.isClaimed(quest.id());

            int titleColor = claimed ? 0xFF88CC88 : (completed ? 0xFFFFD86B : 0xFFFFFFFF);
            String titleStr = Component.translatable(quest.titleKey()).getString()
                    + " (" + progress + "/" + quest.requiredCount() + ")";
            guiGraphics.drawString(this.font, titleStr, panelLeft + 18, rowY + 4, titleColor, false);

            Item rewardItem = BuiltInRegistries.ITEM.get(quest.rewardItem());
            String rewardText = "+" + quest.rewardGeneralXp() + " XP, " + quest.rewardCount() + "x " + rewardItem.getDescription().getString();
            String descStr = Component.translatable(quest.descriptionKey()).getString() + "  [" + rewardText + "]";
            if (this.font.width(descStr) > PANEL_WIDTH - 115) {
                descStr = this.font.plainSubstrByWidth(descStr, PANEL_WIDTH - 120) + "...";
            }
            guiGraphics.drawString(this.font, descStr, panelLeft + 18, rowY + 16, 0xFFBBBBBB, false);

            rowY += 34;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
