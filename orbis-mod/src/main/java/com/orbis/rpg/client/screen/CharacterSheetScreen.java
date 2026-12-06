package com.orbis.rpg.client.screen;

import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.ClassProgress;
import com.orbis.rpg.character.ProgressionMath;
import com.orbis.rpg.client.ClientCharacterCache;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.network.payload.InvestClassPointC2S;
import com.orbis.rpg.origin.OriginDefinition;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.rpgclass.RpgClassDefinition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class CharacterSheetScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 250;

    private final List<Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition>> allClasses = new ArrayList<>();
    private CharacterData lastRenderedData;

    public CharacterSheetScreen() {
        super(Component.translatable("screen.orbis.sheet.title"));
    }

    @Override
    protected void init() {
        super.init();
        allClasses.clear();

        if (this.minecraft != null && this.minecraft.level != null) {
            Registry<RpgClassDefinition> classRegistry =
                    this.minecraft.level.registryAccess().registryOrThrow(OrbisRegistries.CLASS_REGISTRY_KEY);
            allClasses.addAll(classRegistry.entrySet());
            allClasses.sort(Comparator.comparing(e -> e.getKey().location().toString()));
        }

        CharacterData data = ClientCharacterCache.get();
        this.lastRenderedData = data;

        int panelLeft = (this.width - PANEL_WIDTH) / 2;
        int panelTop = (this.height - PANEL_HEIGHT) / 2;

        int classY = panelTop + 78;
        for (Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition> entry : allClasses) {
            ResourceLocation classId = entry.getKey().location();
            Button investBtn = Button.builder(
                            Component.literal("+1"),
                            btn -> OrbisNetwork.sendToServer(new InvestClassPointC2S(classId))
                    )
                    .bounds(panelLeft + PANEL_WIDTH - 44, classY + 2, 26, 18)
                    .build();
            investBtn.active = data.characterCreated() && data.availableClassPoints() > 0;
            this.addRenderableWidget(investBtn);
            classY += 36;
        }

        this.addRenderableWidget(
                Button.builder(Component.translatable("screen.orbis.sheet.quests"), btn -> {
                            if (this.minecraft != null) {
                                this.minecraft.setScreen(new QuestScreen(this));
                            }
                        })
                        .bounds(panelLeft + PANEL_WIDTH - 182, panelTop + PANEL_HEIGHT - 28, 82, 18)
                        .build()
        );

        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.done"), btn -> this.onClose())
                        .bounds(panelLeft + PANEL_WIDTH - 94, panelTop + PANEL_HEIGHT - 28, 80, 18)
                        .build()
        );
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lastRenderedData != ClientCharacterCache.get()) {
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

        CharacterData data = ClientCharacterCache.get();
        Player player = this.minecraft != null ? this.minecraft.player : null;

        String playerName = player != null ? player.getName().getString() : "";
        guiGraphics.drawString(this.font, playerName + " - " + this.title.getString(), panelLeft + 14, panelTop + 10, 0xFFF3E2B3, false);

        Component originLabel = resolveOriginName(data.originId());
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.orbis.sheet.origin", originLabel),
                panelLeft + 14,
                panelTop + 24,
                0xFFD4AF37,
                false
        );

        long reqGeneralXp = ProgressionMath.getRequiredGeneralXp(data.generalLevel());
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.orbis.sheet.general_level", data.generalLevel(), data.generalXp(), reqGeneralXp),
                panelLeft + 14,
                panelTop + 38,
                0xFFFFFFFF,
                false
        );

        drawProgressBar(guiGraphics, panelLeft + 14, panelTop + 50, 180, 6, data.generalXp(), reqGeneralXp, 0xFFD4AF37);

        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.orbis.sheet.class_points", data.availableClassPoints()),
                panelLeft + 214,
                panelTop + 38,
                data.availableClassPoints() > 0 ? 0xFF8BE78B : 0xFFAAAAAA,
                false
        );

        // Left Column: Attributes
        int attrX = panelLeft + 14;
        int attrY = panelTop + 66;
        guiGraphics.fill(attrX - 2, attrY - 2, panelLeft + 202, panelTop + PANEL_HEIGHT - 12, 0x881C1B24);
        guiGraphics.drawString(this.font, Component.translatable("screen.orbis.sheet.attributes"), attrX + 4, attrY + 2, 0xFFD4AF37, false);

        if (player != null) {
            int rowY = attrY + 16;
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, Attributes.MAX_HEALTH);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, Attributes.ARMOR);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, Attributes.ATTACK_DAMAGE);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, Attributes.MOVEMENT_SPEED);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, Attributes.BLOCK_BREAK_SPEED);

            double maxMana = player.getAttributeValue(OrbisAttributes.MAX_MANA);
            guiGraphics.drawString(
                    this.font,
                    Component.translatable("screen.orbis.sheet.mana",
                            AttributeDisplayHelper.formatNumber(data.currentMana()),
                            AttributeDisplayHelper.formatNumber(maxMana)),
                    attrX + 4,
                    rowY,
                    0xFF6EC1FF,
                    false
            );
            rowY += 13;

            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, OrbisAttributes.MANA_REGEN);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, OrbisAttributes.MAGIC_DAMAGE);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, OrbisAttributes.RANGED_DAMAGE);
            rowY = drawAttr(guiGraphics, player, attrX + 4, rowY, OrbisAttributes.SUMMON_DAMAGE);
            drawAttr(guiGraphics, player, attrX + 4, rowY, OrbisAttributes.MAX_SUMMONS);
        }

        // Right Column: Multiclass Panel
        int classX = panelLeft + 212;
        int classBoxTop = panelTop + 64;
        guiGraphics.fill(classX - 2, classBoxTop - 2, panelLeft + PANEL_WIDTH - 12, panelTop + PANEL_HEIGHT - 34, 0x881C1B24);
        guiGraphics.drawString(this.font, Component.translatable("screen.orbis.sheet.classes"), classX + 4, classBoxTop + 2, 0xFFD4AF37, false);

        int classY = panelTop + 78;
        for (Map.Entry<ResourceKey<RpgClassDefinition>, RpgClassDefinition> entry : allClasses) {
            ResourceLocation id = entry.getKey().location();
            RpgClassDefinition def = entry.getValue();
            ClassProgress progress = data.classes().getOrDefault(id.toString(), ClassProgress.EMPTY);
            long reqClassXp = ProgressionMath.getRequiredClassXp(progress.level());

            int color = progress.level() > 0 ? (0xFF000000 | def.accentColor()) : 0xFF888888;
            String name = Component.translatable(def.displayNameKey()).getString();
            guiGraphics.drawString(this.font, name + " - Lv " + progress.level(), classX + 4, classY, color, false);
            guiGraphics.drawString(this.font, progress.xp() + "/" + reqClassXp + " XP", classX + 4, classY + 11, 0xFFBBBBBB, false);
            drawProgressBar(guiGraphics, classX + 4, classY + 22, 154, 4, progress.xp(), reqClassXp, 0xFF000000 | def.accentColor());
            classY += 36;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private int drawAttr(GuiGraphics guiGraphics, Player player, int x, int y, Holder<Attribute> attribute) {
        String name = Component.translatable(attribute.value().getDescriptionId()).getString();
        String value = AttributeDisplayHelper.formatNumber(player.getAttributeValue(attribute));
        guiGraphics.drawString(this.font, name + ": " + value, x, y, 0xFFE6E6E6, false);
        return y + 13;
    }

    private void drawProgressBar(GuiGraphics guiGraphics, int x, int y, int width, int height, long current, long max, int fillColor) {
        guiGraphics.fill(x, y, x + width, y + height, 0xFF2B2A35);
        if (max > 0 && current > 0) {
            int filled = (int) Math.min(width, Math.round(((double) current / (double) max) * width));
            if (filled > 0) {
                guiGraphics.fill(x, y, x + filled, y + height, fillColor);
            }
        }
    }

    private Component resolveOriginName(String originId) {
        if (originId == null || originId.isEmpty() || this.minecraft == null || this.minecraft.level == null) {
            return Component.translatable("orbis.command.status.origin_none");
        }
        ResourceLocation key = ResourceLocation.tryParse(originId);
        if (key == null) {
            return Component.literal(originId);
        }
        Registry<OriginDefinition> registry =
                this.minecraft.level.registryAccess().registryOrThrow(OrbisRegistries.ORIGIN_REGISTRY_KEY);
        OriginDefinition def = registry.get(key);
        return def == null ? Component.literal(originId) : Component.translatable(def.displayNameKey());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
