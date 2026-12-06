package com.orbis.rpg.character;

import com.orbis.rpg.ability.AbilityCooldowns;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.quest.QuestService;
import com.orbis.rpg.summon.SummonManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class PlayerLifecycleHandler {
    private PlayerLifecycleHandler() {
    }

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(PlayerLifecycleHandler::onPlayerLoggedIn);
        gameEventBus.addListener(PlayerLifecycleHandler::onPlayerLoggedOut);
        gameEventBus.addListener(PlayerLifecycleHandler::onPlayerRespawn);
        gameEventBus.addListener(PlayerLifecycleHandler::onPlayerChangedDimension);
        gameEventBus.addListener(PlayerLifecycleHandler::onPlayerClone);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CharacterService.syncFull(serverPlayer);
            SummonManager.syncCount(serverPlayer);
            QuestService.sync(serverPlayer);
            if (!CharacterService.get(serverPlayer).characterCreated()) {
                OrbisNetwork.sendOpenCharacterScreen(serverPlayer, true);
            }
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        AbilityCooldowns.clearPlayer(event.getEntity().getUUID());
        SummonManager.clearTracking(event.getEntity().getUUID());
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CharacterService.syncFull(serverPlayer);
            SummonManager.syncCount(serverPlayer);
            QuestService.sync(serverPlayer);
        }
    }

    private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CharacterService.syncFull(serverPlayer);
            SummonManager.syncCount(serverPlayer);
            QuestService.sync(serverPlayer);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer newPlayer) {
            CharacterService.applyDeathPenalty(newPlayer);
        }
    }
}
