package com.orbis.rpg.client.renderer;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.client.model.RunicGolemModel;
import com.orbis.rpg.mob.entity.RunicGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RunicGolemRenderer extends MobRenderer<RunicGolemEntity, RunicGolemModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "textures/entity/runic_golem.png");

    public RunicGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new RunicGolemModel(context.bakeLayer(RunicGolemModel.LAYER_LOCATION)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(RunicGolemEntity entity) {
        return TEXTURE;
    }
}
