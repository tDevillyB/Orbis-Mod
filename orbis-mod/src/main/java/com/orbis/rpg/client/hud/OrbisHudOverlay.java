package com.orbis.rpg.client.hud;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.ability.AbilityDefinition;
import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.ProgressionMath;
import com.orbis.rpg.client.ClientCharacterCache;
import com.orbis.rpg.client.ClientCooldownCache;
import com.orbis.rpg.client.ClientSkillHelper;
import com.orbis.rpg.client.ClientSummonCache;
import com.orbis.rpg.client.OrbisKeyMappings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Optional;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OrbisHudOverlay {
    private static final ResourceLocation HUD_LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "rpg_hud");

    private OrbisHudOverlay() {
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, HUD_LAYER_ID, OrbisHudOverlay::renderHud);
    }

    private static void renderHud(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        CharacterData data = ClientCharacterCache.get();
        if (!data.characterCreated()) {
            return;
        }

        int screenHeight = guiGraphics.guiHeight();
        int x = 10;
        int baseY = screenHeight - 38;

        double maxMana = player.getAttributeValue(OrbisAttributes.MAX_MANA);
        boolean hasMana = maxMana > 0.0D;

        int panelHeight = hasMana ? 30 : 18;
        int panelWidth = 118;
        int y = hasMana ? baseY - 10 : baseY;

        guiGraphics.fill(x, y, x + panelWidth, y + panelHeight, 0xAA111018);
        guiGraphics.renderOutline(x, y, panelWidth, panelHeight, 0xFF8C7338);

        long reqXp = ProgressionMath.getRequiredGeneralXp(data.generalLevel());
        String lvlText = "Lv " + data.generalLevel();
        guiGraphics.drawString(minecraft.font, lvlText, x + 5, y + 4, 0xFFF3E2B3, true);

        int barX = x + 38;
        int barWidth = panelWidth - 44;
        drawBar(guiGraphics, barX, y + 6, barWidth, 4, data.generalXp(), reqXp, 0xFFD4AF37);

        if (hasMana) {
            double mana = Math.min(data.currentMana(), maxMana);
            drawBar(guiGraphics, x + 5, y + 17, panelWidth - 10, 6, mana, maxMana, 0xFF3E92FF);
            String manaText = Math.round(mana) + "/" + Math.round(maxMana);
            guiGraphics.drawCenteredString(minecraft.font, manaText, x + panelWidth / 2, y + 16, 0xFFEAF6FF);
        }

        int maxSummons = Math.max(0, (int) Math.floor(player.getAttributeValue(OrbisAttributes.MAX_SUMMONS)));
        int activeSummons = ClientSummonCache.getActiveSummons();
        if (maxSummons > 0 || activeSummons > 0) {
            String summonLabel = Component.translatable("hud.orbis.summons", activeSummons, maxSummons).getString();
            int badgeWidth = Math.max(66, minecraft.font.width(summonLabel) + 10);
            int badgeY = y - 15;
            guiGraphics.fill(x, badgeY, x + badgeWidth, badgeY + 13, 0xAA111018);
            guiGraphics.renderOutline(x, badgeY, badgeWidth, 13, 0xFF5A9BA8);
            guiGraphics.drawString(minecraft.font, summonLabel, x + 5, badgeY + 3, 0xFF8BE8FF, true);
        }

        // Quick Skill Slots beside HUD panel
        int slotX = x + panelWidth + 6;
        int slotY = y;
        renderSkillSlot(
                guiGraphics,
                minecraft,
                slotX,
                slotY,
                OrbisKeyMappings.CAST_PRIMARY_SKILL.getTranslatedKeyMessage().getString(),
                ClientSkillHelper.resolvePrimaryAbility(player)
        );
        renderSkillSlot(
                guiGraphics,
                minecraft,
                slotX + 64,
                slotY,
                OrbisKeyMappings.CAST_SECONDARY_SKILL.getTranslatedKeyMessage().getString(),
                ClientSkillHelper.resolveSecondaryAbility(player)
        );
    }

    private static void renderSkillSlot(
            GuiGraphics guiGraphics,
            Minecraft minecraft,
            int x,
            int y,
            String keyLabel,
            Optional<AbilityDefinition> abilityOpt
    ) {
        if (abilityOpt.isEmpty()) {
            return;
        }
        AbilityDefinition ability = abilityOpt.get();
        int width = 60;
        int height = 24;

        guiGraphics.fill(x, y, x + width, y + height, 0xAA111018);
        guiGraphics.renderOutline(x, y, width, height, 0xFF5D5340);

        String name = Component.translatable(ability.nameKey()).getString();
        if (name.length() > 9) {
            name = name.substring(0, 8) + ".";
        }
        guiGraphics.drawString(minecraft.font, "[" + keyLabel + "]", x + 3, y + 3, 0xFFD4AF37, false);
        guiGraphics.drawString(minecraft.font, name, x + 3, y + 13, 0xFFEFEFEF, false);

        double remainingSec = ClientCooldownCache.getRemainingSeconds(ability.id());
        if (remainingSec > 0.0D) {
            float progress = ClientCooldownCache.getCooldownProgress(ability.id());
            int overlayHeight = Math.max(1, Math.round(height * progress));
            guiGraphics.fill(x + 1, y + height - overlayHeight, x + width - 1, y + height - 1, 0x99000000);
            String cdText = String.format("%.1fs", remainingSec);
            guiGraphics.drawCenteredString(minecraft.font, cdText, x + width / 2, y + 8, 0xFFFF9B9B);
        }
    }

    private static void drawBar(GuiGraphics guiGraphics, int x, int y, int width, int height, double current, double max, int fillColor) {
        guiGraphics.fill(x, y, x + width, y + height, 0xFF23222C);
        if (max > 0.0D && current > 0.0D) {
            int filled = (int) Math.min(width, Math.round((current / max) * width));
            if (filled > 0) {
                guiGraphics.fill(x, y, x + filled, y + height, fillColor);
            }
        }
    }
}
