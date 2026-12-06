package com.orbis.rpg.client.model;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.mob.entity.ArchonBossEntity;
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

public class ArchonBossModel extends HierarchicalModel<ArchonBossEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "archon_boss"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart leftOrb;
    private final ModelPart rightOrb;

    public ArchonBossModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.leftOrb = root.getChild("left_orb");
        this.rightOrb = root.getChild("right_orb");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild(
                "head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.0F, 0.0F)
        );
        head.addOrReplaceChild(
                "crown",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.5F, -4.0F, 8.0F, 3.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );
        partdefinition.addOrReplaceChild(
                "torso",
                CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -14.0F, -3.0F, 10.0F, 14.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 12.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create().texOffs(32, 16).addBox(-4.0F, -2.0F, -2.5F, 4.0F, 14.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(-5.5F, 0.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create().texOffs(42, 36).addBox(0.0F, -2.0F, -2.5F, 4.0F, 14.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(5.5F, 0.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create().texOffs(0, 38).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(-2.5F, 12.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create().texOffs(20, 38).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(2.5F, 12.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "left_orb",
                CubeListBuilder.create().texOffs(50, 16).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(9.0F, -4.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
                "right_orb",
                CubeListBuilder.create().texOffs(50, 16).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-9.0F, -4.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ArchonBossEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.0F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.0F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.8F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;

        float bob = Mth.sin(ageInTicks * 0.14F) * 1.5F;
        this.leftOrb.y = -4.0F + bob;
        this.rightOrb.y = -4.0F - bob;
        this.leftOrb.yRot = ageInTicks * 0.1F;
        this.rightOrb.yRot = -ageInTicks * 0.1F;
    }
}
