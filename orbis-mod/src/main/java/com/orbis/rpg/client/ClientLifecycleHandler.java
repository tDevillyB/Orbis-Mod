package com.orbis.rpg.client;

import com.orbis.rpg.OrbisMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ClientLifecycleHandler {
    private ClientLifecycleHandler() {
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCharacterCache.clear();
        ClientCooldownCache.clear();
        ClientSummonCache.clear();
        ClientQuestCache.clear();
    }
}
