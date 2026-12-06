package com.orbis.rpg.client.renderer;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.IronSentinelModel;
import com.orbis.rpg.summon.entity.IronSentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class IronSentinelRenderer extends MobRenderer<IronSentinelEntity, IronSentinelModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "textures/entity/iron_sentinel.png");

    public IronSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new IronSentinelModel(context.bakeLayer(IronSentinelModel.LAYER_LOCATION)), 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(IronSentinelEntity entity) {
        return TEXTURE;
    }
}
