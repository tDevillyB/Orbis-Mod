package com.orbis.rpg.client.model;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.summon.entity.IronSentinelEntity;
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

public class IronSentinelModel extends HierarchicalModel<IronSentinelEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "iron_sentinel"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public IronSentinelModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );

        PartDefinition torso = partdefinition.addOrReplaceChild(
                "torso",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-5.0F, -12.0F, -3.0F, 10.0F, 11.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 15.0F, 0.0F)
        );

        torso.addOrReplaceChild(
                "chest_core",
                CubeListBuilder.create()
                        .texOffs(34, 0)
                        .addBox(-2.0F, -9.0F, -3.5F, 4.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        partdefinition.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(34, 16)
                        .addBox(-3.5F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-5.5F, 4.5F, 0.0F)
        );

        partdefinition.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(34, 34)
                        .addBox(-0.5F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(5.5F, 4.5F, 0.0F)
        );

        partdefinition.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-2.5F, 15.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(17, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(2.5F, 15.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(
            IronSentinelEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.1F * limbSwingAmount;

        float attackSwing = entity.swingTime > 0 ? Mth.sin(entity.getAttackAnim(0.0F) * Mth.PI) * 1.2F : 0.0F;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.9F * limbSwingAmount - attackSwing;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.9F * limbSwingAmount - attackSwing * 0.6F;
    }
}
