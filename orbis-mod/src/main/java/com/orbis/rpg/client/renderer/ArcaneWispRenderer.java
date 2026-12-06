package com.orbis.rpg.client.renderer;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.ArcaneWispModel;
import com.orbis.rpg.summon.entity.ArcaneWispEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArcaneWispRenderer extends MobRenderer<ArcaneWispEntity, ArcaneWispModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "textures/entity/arcane_wisp.png");

    public ArcaneWispRenderer(EntityRendererProvider.Context context) {
        super(context, new ArcaneWispModel(context.bakeLayer(ArcaneWispModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(ArcaneWispEntity entity) {
        return TEXTURE;
    }
}
