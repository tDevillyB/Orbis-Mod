package com.orbis.rpg.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.orbis.rpg.ritual.block.RitualAltarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RitualAltarRenderer implements BlockEntityRenderer<RitualAltarBlockEntity> {
    public RitualAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            RitualAltarBlockEntity altar,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack stack = altar.getStoredItem();
        if (stack.isEmpty() || altar.getLevel() == null) {
            return;
        }

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        float time = (altar.getLevel().getGameTime() + partialTick);
        float bob = (float) Math.sin(time * 0.08F) * 0.06F;
        float speed = altar.isActive() ? 5.0F : 1.6F;
        float spin = (time * speed) % 360.0F;
        float lift = altar.isActive() ? 0.12F * altar.getProgressRatio() : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.24D + bob + lift, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.scale(0.55F, 0.55F, 0.55F);

        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                altar.getLevel(),
                (int) altar.getBlockPos().asLong()
        );
        poseStack.popPose();
    }
}
