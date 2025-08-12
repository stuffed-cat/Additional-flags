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
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.SimpleTexture;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class CustomBannerRenderer implements BlockEntityRenderer<CustomBannerBlockEntity> {
    private static final Map<ResourceLocation, float[]> boundsCache = new ConcurrentHashMap<>();
    public CustomBannerRenderer(BlockEntityRendererProvider.Context context) {}

    private float[] getBounds(ResourceLocation texture) {
        if (boundsCache.containsKey(texture)) return boundsCache.get(texture);
        float minX = 0f, maxX = 1f, minY = 0f, maxY = 1f;
        try {
            InputStream stream = Minecraft.getInstance().getResourceManager().open(texture);
            BufferedImage img = ImageIO.read(stream);
            int w = img.getWidth(), h = img.getHeight();
            int left = w, right = 0, top = h, bottom = 0;
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    int alpha = (img.getRGB(x, y) >> 24) & 0xff;
                    if (alpha > 16) {
                        if (x < left) left = x;
                        if (x > right) right = x;
                        if (y < top) top = y;
                        if (y > bottom) bottom = y;
                    }
                }
            }
            minX = left / (float)w;
            maxX = (right+1) / (float)w;
            minY = top / (float)h;
            maxY = (bottom+1) / (float)h;
        } catch (Exception e) {
            minX = 0f; maxX = 1f; minY = 0f; maxY = 1f;
        }
        float[] bounds = new float[]{minX, maxX, minY, maxY};
        boundsCache.put(texture, bounds);
        return bounds;
    }

    @Override
    public void render(CustomBannerBlockEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = entity.getBlockState();
        String regName = state.getBlock().getDescriptionId().replace("block.additional_flags.", "");
        ResourceLocation texture = new ResourceLocation("additional_flags", "textures/entity/banner/" + regName.replace("banner_", "p") + ".png");
        float[] bounds = getBounds(texture);
        float minX = bounds[0], maxX = bounds[1], minY = bounds[2], maxY = bounds[3];
        float imgW = maxX - minX;
        float imgH = maxY - minY;
        float scale = Math.min(1.0f/imgW, 2.0f/imgH);
        float offsetX = (1.0f - imgW*scale)/2f;
        float offsetY = (2.0f - imgH*scale)/2f;
        poseStack.pushPose();
        // 处理方块方向
        if (state.getBlock() instanceof BannerBlock) {
            float rot = state.getValue(BannerBlock.ROTATION) * 360.0F / 16.0F;
            poseStack.translate(0.5, 0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
            poseStack.translate(-0.5, 0, -0.5);
        } else if (state.getBlock() instanceof WallBannerBlock) {
            Direction facing = state.getValue(WallBannerBlock.FACING);
            float rot = facing.toYRot();
            poseStack.translate(0.5, 0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
            poseStack.translate(-0.5, 0, -0.5);
        }
        poseStack.translate(0.5 + offsetX, offsetY, 0.5);
        poseStack.scale(imgW*scale, imgH*scale, 0.01F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        // 正面
        vertexConsumer.vertex(matrix, -0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, -0.5f, 1f, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, 0.5f, 1f, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, 0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        // 背面（顶点顺序与正面一致，UV不镜像）
        vertexConsumer.vertex(matrix, 0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, 0.5f, 1f, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, -0.5f, 1f, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, -0.5f, 0f, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        poseStack.popPose();
    }
}
