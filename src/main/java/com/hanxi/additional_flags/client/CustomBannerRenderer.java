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
import net.minecraft.core.registries.BuiltInRegistries;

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
            int left = w, right = -1, top = h, bottom = -1;
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    int argb = img.getRGB(x, y);
                    int alpha = (argb >> 24) & 0xff;
                    if (alpha > 16) {
                        if (x < left) left = x;
                        if (x > right) right = x;
                        if (y < top) top = y;
                        if (y > bottom) bottom = y;
                    }
                }
            }
            if (right < left || bottom < top) {
                minX = 0f; maxX = 1f; minY = 0f; maxY = 1f;
            } else {
                minX = left / (float)w;
                maxX = (right + 1) / (float)w;
                minY = top / (float)h;
                maxY = (bottom + 1) / (float)h;
            }
        } catch (Exception e) {
            minX = 0f; maxX = 1f; minY = 0f; maxY = 1f;
        }
        float[] bounds = new float[]{minX, maxX, minY, maxY};
        System.out.println("[CustomBannerRenderer] bounds: minX="+minX+", maxX="+maxX+", minY="+minY+", maxY="+maxY);
        boundsCache.put(texture, bounds);
        return bounds;
    }

    @Override
    public void render(CustomBannerBlockEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = entity.getBlockState();
        String regName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (regName.endsWith("_wall")) {
            regName = regName.substring(0, regName.length() - 5);
        }
        ResourceLocation texture = new ResourceLocation("additional_flags", "textures/entity/banner/" + regName.replace("banner_", "p") + ".png");
        InputStream testStream = null;
        try {
            testStream = Minecraft.getInstance().getResourceManager().open(texture);
        } catch (Exception e) {
            System.out.println("[CustomBannerRenderer] 贴图不存在: " + texture + "，使用默认贴图");
            texture = new ResourceLocation("minecraft", "textures/entity/banner/base.png");
        } finally {
            if (testStream != null) try { testStream.close(); } catch (Exception ignore) {}
        }
        float[] bounds = getBounds(texture);
        float minX = bounds[0], maxX = bounds[1], minY = bounds[2], maxY = bounds[3];
        float imgW = maxX - minX;
        float imgH = maxY - minY;
        float scale = Math.min(1f / imgW, 2.0f / imgH);
        // 正确居中偏移，内容区域中心对齐方块中心
        float offsetX = 0.5f - imgW * scale / 2f;
        float offsetY = 0 - minY * scale;
        if (state.getBlock() instanceof WallBannerBlock) {
            scale = Math.min(1.0f / imgW, 1.0f / imgH);
            offsetX = 1f - imgW * scale / 2f;
            offsetY = 0 - minY * scale;
        }
        System.out.println("[CustomBannerRenderer] scale="+scale+", offsetX="+offsetX+", offsetY="+offsetY);
        poseStack.pushPose();
        if (state.getBlock() instanceof BannerBlock) {
            float rot = state.getValue(BannerBlock.ROTATION) * 360.0F / 16.0F;
            poseStack.translate(0.5, 0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
            poseStack.translate(offsetX, offsetY, 0.0);
        } else if (state.getBlock() instanceof WallBannerBlock) {
            Direction facing = state.getValue(WallBannerBlock.FACING);
            float rot = facing.toYRot();
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
            poseStack.translate(-0.5, 0.0, -0.5);
            float wallOffset = 0.0625F + 0.375F;
            switch (facing) {
                case NORTH:
                    poseStack.translate(0.0, 0.0, -wallOffset);
                    break;
                case SOUTH:
                    poseStack.translate(0.0, 0.0, wallOffset);
                    break;
                case WEST:
                    poseStack.translate(-wallOffset, 0.0, 0.0);
                    break;
                case EAST:
                    poseStack.translate(wallOffset, 0.0, 0.0);
                    break;
            }
            poseStack.translate(offsetX, offsetY, 0.0);
        } else {
            poseStack.translate(0.5, 0, 0.5);
            poseStack.translate(offsetX, offsetY, 0.0);
        }
        poseStack.scale(scale, scale, 0.01F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        float x0 = -imgW/2;
        float x1 = imgW/2;
        float y0 = (1-imgH)/2;
        float y1 = (1+imgH)/2;
        float zOffset = -0.2F; // 防止Z-fighting
        // 正面
        vertexConsumer.vertex(matrix, x0, y0, zOffset)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y1, zOffset)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y1, zOffset)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y0, zOffset)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        // 背面
        vertexConsumer.vertex(matrix, x1, y0, -zOffset)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y1, -zOffset)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y1, -zOffset)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y0, -zOffset)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        poseStack.popPose();
    }
}
