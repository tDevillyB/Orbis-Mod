package com.orbis.rpg.client;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.renderer.RitualAltarRenderer;
import com.orbis.rpg.client.renderer.RitualPedestalRenderer;
import com.orbis.rpg.ritual.OrbisBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OrbisClientBlocks {
    private OrbisClientBlocks() {
    }

    @SubscribeEvent
    public static void onRegisterBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(OrbisBlockEntities.RITUAL_ALTAR.get(), RitualAltarRenderer::new);
        event.registerBlockEntityRenderer(OrbisBlockEntities.RITUAL_PEDESTAL.get(), RitualPedestalRenderer::new);
    }
}
