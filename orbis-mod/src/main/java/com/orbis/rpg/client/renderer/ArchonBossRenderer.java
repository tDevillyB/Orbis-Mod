package com.orbis.rpg.client.renderer;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.ArchonBossModel;
import com.orbis.rpg.mob.entity.ArchonBossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArchonBossRenderer extends MobRenderer<ArchonBossEntity, ArchonBossModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "textures/entity/archon_boss.png");

    public ArchonBossRenderer(EntityRendererProvider.Context context) {
        super(context, new ArchonBossModel(context.bakeLayer(ArchonBossModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public ResourceLocation getTextureLocation(ArchonBossEntity entity) {
        return TEXTURE;
    }
}
