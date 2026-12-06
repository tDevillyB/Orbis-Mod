package com.orbis.rpg.client;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.ArcaneWispModel;
import com.orbis.rpg.client.model.ArchonBossModel;
import com.orbis.rpg.client.model.IronSentinelModel;
import com.orbis.rpg.client.model.RunicGolemModel;
import com.orbis.rpg.client.model.ShadowStalkerModel;
import com.orbis.rpg.client.renderer.ArcaneWispRenderer;
import com.orbis.rpg.client.renderer.ArchonBossRenderer;
import com.orbis.rpg.client.renderer.IronSentinelRenderer;
import com.orbis.rpg.client.renderer.RunicGolemRenderer;
import com.orbis.rpg.client.renderer.ShadowStalkerRenderer;
import com.orbis.rpg.summon.OrbisEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OrbisClientEntities {
    private OrbisClientEntities() {
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ArcaneWispModel.LAYER_LOCATION, ArcaneWispModel::createBodyLayer);
        event.registerLayerDefinition(IronSentinelModel.LAYER_LOCATION, IronSentinelModel::createBodyLayer);
        event.registerLayerDefinition(ShadowStalkerModel.LAYER_LOCATION, ShadowStalkerModel::createBodyLayer);
        event.registerLayerDefinition(RunicGolemModel.LAYER_LOCATION, RunicGolemModel::createBodyLayer);
        event.registerLayerDefinition(ArchonBossModel.LAYER_LOCATION, ArchonBossModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OrbisEntities.ARCANE_WISP.get(), ArcaneWispRenderer::new);
        event.registerEntityRenderer(OrbisEntities.IRON_SENTINEL.get(), IronSentinelRenderer::new);
        event.registerEntityRenderer(OrbisEntities.SHADOW_STALKER.get(), ShadowStalkerRenderer::new);
        event.registerEntityRenderer(OrbisEntities.RUNIC_GOLEM.get(), RunicGolemRenderer::new);
        event.registerEntityRenderer(OrbisEntities.ARCHON_BOSS.get(), ArchonBossRenderer::new);
    }
}
