package com.orbis.rpg.client.screen;

import com.orbis.rpg.attribute.AttributeBonus;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.network.payload.CreateCharacterC2S;
import com.orbis.rpg.origin.OriginDefinition;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.rpgclass.RpgClassDefinition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class CharacterCreationScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 250;

    private final List<Map.Entry<ResourceKey<OriginDefinition>, OriginDefinition>> origins = new ArrayList<>();
    private final List<Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition>> starterClasses = new ArrayList<>();

    private ResourceLocation selectedOriginId;
    private ResourceLocation selectedClassId;

    public CharacterCreationScreen() {
        super(Component.translatable("screen.orbis.creation.title"));
    }

    @Override
    protected void init() {
        super.init();
        origins.clear();
        starterClasses.clear();

        if (this.minecraft != null && this.minecraft.level != null) {
            Registry<OriginDefinition> originRegistry =
                    this.minecraft.level.registryAccess().registryOrThrow(OrbisRegistries.ORIGIN_REGISTRY_KEY);
            origins.addAll(originRegistry.entrySet());
            origins.sort(Comparator.comparing(e -> e.getKey().location().toString()));

            Registry<RpgClassDefinition> classRegistry =
                    this.minecraft.level.registryAccess().registryOrThrow(OrbisRegistries.CLASS_REGISTRY_KEY);
            for (Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition> entry : classRegistry.entrySet()) {
                if (entry.getValue().starterAvailable()) {
                    starterClasses.add(entry);
                }
            }
            starterClasses.sort(Comparator.comparing(e -> e.getKey().location().toString()));
        }

        if (selectedOriginId == null && !origins.isEmpty()) {
            selectedOriginId = origins.getFirst().getKey().location();
        }
        if (selectedClassId == null && !starterClasses.isEmpty()) {
            selectedClassId = starterClasses.getFirst().getKey().location();
        }

        int panelLeft = (this.width - PANEL_WIDTH) / 2;
        int panelTop = (this.height - PANEL_HEIGHT) / 2;

        int originY = panelTop + 44;
        for (Map.Entry<ResourceKey<OriginDefinition>, OriginDefinition> entry : origins) {
            ResourceLocation id = entry.getKey().location();
            boolean isSelected = id.equals(selectedOriginId);
            Component label = Component.literal((isSelected ? "> " : "")
                    + Component.translatable(entry.getValue().displayNameKey()).getString());
            this.addRenderableWidget(
                    Button.builder(label, btn -> {
                                this.selectedOriginId = id;
                                this.rebuildWidgets();
                            })
                            .bounds(panelLeft + 14, originY, 108, 20)
                            .build()
            );
            originY += 24;
        }

        int classY = panelTop + 44;
        for (Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition> entry : starterClasses) {
            ResourceLocation id = entry.getKey().location();
            boolean isSelected = id.equals(selectedClassId);
            Component label = Component.literal((isSelected ? "> " : "")
                    + Component.translatable(entry.getValue().displayNameKey()).getString());
            this.addRenderableWidget(
                    Button.builder(label, btn -> {
                                this.selectedClassId = id;
                                this.rebuildWidgets();
                            })
                            .bounds(panelLeft + 132, classY, 108, 20)
                            .build()
            );
            classY += 24;
        }

        Button confirmBtn = Button.builder(
                        Component.translatable("screen.orbis.creation.confirm"),
                        btn -> {
                            if (selectedOriginId != null && selectedClassId != null) {
                                OrbisNetwork.sendToServer(new CreateCharacterC2S(selectedOriginId, selectedClassId));
                                this.onClose();
                            }
                        })
                .bounds(panelLeft + PANEL_WIDTH - 154, panelTop + PANEL_HEIGHT - 30, 140, 20)
                .build();
        confirmBtn.active = selectedOriginId != null && selectedClassId != null;
        this.addRenderableWidget(confirmBtn);

        this.addRenderableWidget(
                Button.builder(Component.translatable("screen.orbis.creation.later"), btn -> this.onClose())
                        .bounds(panelLeft + 14, panelTop + PANEL_HEIGHT - 30, 100, 20)
                        .build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int panelLeft = (this.width - PANEL_WIDTH) / 2;
        int panelTop = (this.height - PANEL_HEIGHT) / 2;
        int panelRight = panelLeft + PANEL_WIDTH;
        int panelBottom = panelTop + PANEL_HEIGHT;

        guiGraphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xEE14131A);
        guiGraphics.renderOutline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFFD4AF37);

        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, panelTop + 10, 0xFFF3E2B3);
        guiGraphics.drawString(this.font, Component.translatable("screen.orbis.creation.origins"), panelLeft + 14, panelTop + 30, 0xFFD4AF37, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.orbis.creation.classes"), panelLeft + 132, panelTop + 30, 0xFFD4AF37, false);
        guiGraphics.drawString(this.font, Component.translatable("screen.orbis.creation.preview"), panelLeft + 252, panelTop + 30, 0xFFD4AF37, false);

        int previewX = panelLeft + 252;
        int previewWidth = 154;
        guiGraphics.fill(previewX - 4, panelTop + 42, panelRight - 12, panelBottom - 38, 0x991C1B24);
        guiGraphics.renderOutline(previewX - 4, panelTop + 42, previewWidth + 6, PANEL_HEIGHT - 80, 0xFF524732);

        int y = panelTop + 48;
        OriginDefinition origin = getSelectedOrigin();
        if (origin != null) {
            guiGraphics.drawString(
                    this.font,
                    Component.translatable(origin.displayNameKey()),
                    previewX + 2,
                    y,
                    0xFF000000 | origin.accentColor(),
                    false
            );
            y += 12;
            y = drawWrapped(guiGraphics, Component.translatable(origin.descriptionKey()), previewX + 2, y, previewWidth - 4, 0xFFCCCCCC);
            if (origin.xpMultiplier() != 1.0D) {
                guiGraphics.drawString(
                        this.font,
                        Component.translatable("screen.orbis.xp_bonus", Math.round((origin.xpMultiplier() - 1.0D) * 100.0D)),
                        previewX + 2,
                        y,
                        0xFF8BE78B,
                        false
                );
                y += 10;
            }
            for (AttributeBonus bonus : origin.bonuses()) {
                int color = bonus.amount() >= 0.0D ? 0xFF8BE78B : 0xFFE57373;
                guiGraphics.drawString(this.font, AttributeDisplayHelper.formatBonus(bonus), previewX + 2, y, color, false);
                y += 10;
            }
            y += 6;
        }

        RpgClassDefinition starterClass = getSelectedClass();
        if (starterClass != null) {
            guiGraphics.drawString(
                    this.font,
                    Component.translatable(starterClass.displayNameKey()),
                    previewX + 2,
                    y,
                    0xFF000000 | starterClass.accentColor(),
                    false
            );
            y += 12;
            y = drawWrapped(guiGraphics, Component.translatable(starterClass.descriptionKey()), previewX + 2, y, previewWidth - 4, 0xFFCCCCCC);
            for (AttributeBonus bonus : starterClass.unlockBonuses()) {
                guiGraphics.drawString(this.font, AttributeDisplayHelper.formatBonus(bonus), previewX + 2, y, 0xFF9CD3FF, false);
                y += 10;
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private int drawWrapped(GuiGraphics guiGraphics, Component text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = this.font.split(text, width);
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawString(this.font, line, x, y, color, false);
            y += 10;
        }
        return y + 2;
    }

    private OriginDefinition getSelectedOrigin() {
        for (Map.Entry<ResourceKey<OriginDefinition>, OriginDefinition> entry : origins) {
            if (entry.getKey().location().equals(selectedOriginId)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private RpgClassDefinition getSelectedClass() {
        for (Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition> entry : starterClasses) {
            if (entry.getKey().location().equals(selectedClassId)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
