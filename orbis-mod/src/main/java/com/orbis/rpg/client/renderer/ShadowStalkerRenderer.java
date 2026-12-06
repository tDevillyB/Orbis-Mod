package com.orbis.rpg.client.renderer;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.ShadowStalkerModel;
import com.orbis.rpg.mob.entity.ShadowStalkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ShadowStalkerRenderer extends MobRenderer<ShadowStalkerEntity, ShadowStalkerModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "textures/entity/shadow_stalker.png");

    public ShadowStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadowStalkerModel(context.bakeLayer(ShadowStalkerModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(ShadowStalkerEntity entity) {
        return TEXTURE;
    }
}
