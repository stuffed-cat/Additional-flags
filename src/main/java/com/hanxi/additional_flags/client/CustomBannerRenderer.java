package com.hanxi.additional_flags.client;

import com.hanxi.additional_flags.CustomBannerBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix3f;

public class CustomBannerRenderer implements BlockEntityRenderer<CustomBannerBlockEntity> {
    public CustomBannerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CustomBannerBlockEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = entity.getBlockState();
        String regName = state.getBlock().getDescriptionId().replace("block.additional_flags.", "");
        ResourceLocation texture = new ResourceLocation("additional_flags", "textures/entity/banner/" + regName.replace("banner_", "p") + ".png");
        poseStack.pushPose();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        // 渲染一个 1x2 的矩形旗帜，补全所有顶点属性
        vertexConsumer.vertex(matrix, -0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(0f, 1f)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, -0.5f, 2f, 0f)
            .color(255, 255, 255, 255)
            .uv(0f, 0f)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, 0.5f, 2f, 0f)
            .color(255, 255, 255, 255)
            .uv(1f, 0f)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, 0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(1f, 1f)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        poseStack.popPose();
    }
}
