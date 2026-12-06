package com.orbis.rpg.magic;

import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.config.OrbisServerConfig;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ManaTickHandler {
    private ManaTickHandler() {
    }

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(ManaTickHandler::onPlayerTickPost);
    }

    private static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 10 != 0 || !player.isAlive()) {
            return;
        }

        double maxMana = CharacterService.getMaxMana(player);
        if (maxMana <= 0.0D) {
            return;
        }

        CharacterData data = CharacterService.get(player);
        if (data.currentMana() >= maxMana) {
            return;
        }

        double regenPerSecond = player.getAttributeValue(OrbisAttributes.MANA_REGEN);
        if (regenPerSecond <= 0.0D) {
            regenPerSecond = OrbisServerConfig.INSTANCE.baseManaRegenPerSecond.get();
        }
        if (regenPerSecond <= 0.0D) {
            return;
        }

        double nextMana = Math.min(maxMana, data.currentMana() + regenPerSecond * 0.5D);
        if (Double.compare(nextMana, data.currentMana()) != 0) {
            CharacterService.setCurrentMana(player, nextMana);
        }
    }
}
