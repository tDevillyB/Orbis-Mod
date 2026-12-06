package com.orbis.rpg.network;

import com.orbis.rpg.ability.AbilityExecutor;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.client.ClientCharacterCache;
import com.orbis.rpg.client.ClientCooldownCache;
import com.orbis.rpg.client.ClientQuestCache;
import com.orbis.rpg.client.ClientScreenOpener;
import com.orbis.rpg.client.ClientSummonCache;
import com.orbis.rpg.network.payload.CastAbilityC2S;
import com.orbis.rpg.network.payload.ClaimQuestC2S;
import com.orbis.rpg.network.payload.CreateCharacterC2S;
import com.orbis.rpg.network.payload.InvestClassPointC2S;
import com.orbis.rpg.network.payload.OpenCharacterScreenS2C;
import com.orbis.rpg.network.payload.SyncCharacterFullS2C;
import com.orbis.rpg.network.payload.SyncCooldownS2C;
import com.orbis.rpg.network.payload.SyncManaS2C;
import com.orbis.rpg.network.payload.SyncQuestsS2C;
import com.orbis.rpg.network.payload.SyncSummonsS2C;
import com.orbis.rpg.quest.QuestData;
import com.orbis.rpg.quest.QuestService;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class OrbisNetwork {
    private static final String PROTOCOL_VERSION = "5";

    private OrbisNetwork() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(OrbisNetwork::onRegisterPayloadHandlers);
    }

    private static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToClient(
                SyncCharacterFullS2C.TYPE,
                SyncCharacterFullS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientCharacterCache.updateFull(payload.data()))
        );

        registrar.playToClient(
                SyncManaS2C.TYPE,
                SyncManaS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientCharacterCache.updateMana(payload.currentMana()))
        );

        registrar.playToClient(
                OpenCharacterScreenS2C.TYPE,
                OpenCharacterScreenS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientScreenOpener.openCharacterScreen(payload.creationMode()))
        );

        registrar.playToClient(
                SyncCooldownS2C.TYPE,
                SyncCooldownS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientCooldownCache.setCooldown(payload.abilityId(), payload.cooldownTicks()))
        );

        registrar.playToClient(
                SyncSummonsS2C.TYPE,
                SyncSummonsS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientSummonCache.setActiveSummons(payload.activeSummons()))
        );

        registrar.playToClient(
                SyncQuestsS2C.TYPE,
                SyncQuestsS2C.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientQuestCache.update(payload.data()))
        );

        registrar.playToServer(
                CreateCharacterC2S.TYPE,
                CreateCharacterC2S.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        CharacterService.createCharacter(serverPlayer, payload.originId(), payload.startingClassId());
                    }
                })
        );

        registrar.playToServer(
                InvestClassPointC2S.TYPE,
                InvestClassPointC2S.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        CharacterService.investClassPoint(serverPlayer, payload.classId());
                    }
                })
        );

        registrar.playToServer(
                CastAbilityC2S.TYPE,
                CastAbilityC2S.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        AbilityExecutor.tryCast(serverPlayer, payload.abilityId());
                    }
                })
        );

        registrar.playToServer(
                ClaimQuestC2S.TYPE,
                ClaimQuestC2S.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        QuestService.claimQuest(serverPlayer, payload.questId());
                    }
                })
        );
    }

    public static void sendFullSync(ServerPlayer player, CharacterData data) {
        PacketDistributor.sendToPlayer(player, new SyncCharacterFullS2C(data));
    }

    public static void sendManaSync(ServerPlayer player, double currentMana) {
        PacketDistributor.sendToPlayer(player, new SyncManaS2C(currentMana));
    }

    public static void sendCooldownSync(ServerPlayer player, ResourceLocation abilityId, int cooldownTicks) {
        PacketDistributor.sendToPlayer(player, new SyncCooldownS2C(abilityId, cooldownTicks));
    }

    public static void sendSummonsSync(ServerPlayer player, int activeSummons) {
        PacketDistributor.sendToPlayer(player, new SyncSummonsS2C(activeSummons));
    }

    public static void sendQuestsSync(ServerPlayer player, QuestData data) {
        PacketDistributor.sendToPlayer(player, new SyncQuestsS2C(data));
    }

    public static void sendOpenCharacterScreen(ServerPlayer player, boolean creationMode) {
        PacketDistributor.sendToPlayer(player, new OpenCharacterScreenS2C(creationMode));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
