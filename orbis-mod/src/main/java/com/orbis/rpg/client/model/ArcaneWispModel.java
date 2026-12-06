package com.orbis.rpg.client.model;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.summon.entity.ArcaneWispEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ArcaneWispModel extends HierarchicalModel<ArcaneWispEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "arcane_wisp"), "main");

    private final ModelPart root;
    private final ModelPart core;
    private final ModelPart crown;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public ArcaneWispModel(ModelPart root) {
        this.root = root;
        this.core = root.getChild("core");
        this.crown = this.core.getChild("crown");
        this.leftWing = this.core.getChild("left_wing");
        this.rightWing = this.core.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition core = partdefinition.addOrReplaceChild(
                "core",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 16.0F, 0.0F)
        );

        core.addOrReplaceChild(
                "crown",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -4.0F, 0.0F)
        );

        core.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(0.0F, -2.5F, -2.0F, 1.0F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(3.5F, -0.5F, 0.0F)
        );

        core.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create()
                        .texOffs(12, 20)
                        .addBox(-1.0F, -2.5F, -2.0F, 1.0F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-3.5F, -0.5F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(
            ArcaneWispEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        this.core.y = 16.0F + Mth.sin(ageInTicks * 0.16F) * 1.4F;
        this.core.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.core.xRot = headPitch * 0.5F * Mth.DEG_TO_RAD;

        this.crown.yRot = ageInTicks * 0.08F;

        float flap = Mth.sin(ageInTicks * 0.45F) * 0.35F;
        this.leftWing.zRot = 0.25F + flap;
        this.rightWing.zRot = -0.25F - flap;
    }
}
