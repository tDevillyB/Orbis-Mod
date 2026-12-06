package com.orbis.rpg.client;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.network.payload.CastAbilityC2S;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ClientInputHandler {
    private ClientInputHandler() {
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }

        while (OrbisKeyMappings.OPEN_CHARACTER_SCREEN.consumeClick()) {
            ClientScreenOpener.openCharacterScreen(false);
        }

        while (OrbisKeyMappings.CAST_PRIMARY_SKILL.consumeClick()) {
            ClientSkillHelper.resolvePrimaryAbility(minecraft.player)
                    .ifPresent(ability -> OrbisNetwork.sendToServer(new CastAbilityC2S(ability.id())));
        }

        while (OrbisKeyMappings.CAST_SECONDARY_SKILL.consumeClick()) {
            ClientSkillHelper.resolveSecondaryAbility(minecraft.player)
                    .ifPresent(ability -> OrbisNetwork.sendToServer(new CastAbilityC2S(ability.id())));
        }
    }
}
