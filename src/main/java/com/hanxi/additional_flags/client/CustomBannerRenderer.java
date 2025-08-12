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
                    int r = (argb >> 16) & 0xff;
                    int g = (argb >> 8) & 0xff;
                    int b = argb & 0xff;
                    // 视为透明：alpha低于16 或接近白色（r,g,b都大于240）
                    if (alpha > 16 && !(r > 240 && g > 240 && b > 240)) {
                        if (x < left) left = x;
                        if (x > right) right = x;
                        if (y < top) top = y;
                        if (y > bottom) bottom = y;
                    }
                }
            }
            // 如果整张图片都是透明，则使用默认全图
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
        boundsCache.put(texture, bounds);
        return bounds;
    }

    @Override
    public void render(CustomBannerBlockEntity entity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = entity.getBlockState();
        // 使用 Block 注册名，兼容新版 Forge
        String regName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (regName.endsWith("_wall")) {
            regName = regName.substring(0, regName.length() - 5); // 去除 _wall
        }
        // 兼容所有资源路径，强制使用绝对路径
        ResourceLocation texture = new ResourceLocation("additional_flags", "textures/entity/banner/" + regName.replace("banner_", "p") + ".png");
        // 检查资源是否存在，否则 fallback 到默认贴图
        InputStream testStream = null;
        try {
            testStream = Minecraft.getInstance().getResourceManager().open(texture);
        } catch (Exception e) {
            System.out.println("[CustomBannerRenderer] 贴图不存在: " + texture + "，使用默认贴图");
            texture = new ResourceLocation("minecraft", "textures/entity/banner/base.png");
        } finally {
            if (testStream != null) try { testStream.close(); } catch (Exception ignore) {}
        }
        System.out.println("[CustomBannerRenderer] banner texture path: " + texture);
    float[] bounds = getBounds(texture);
    float minX = bounds[0], maxX = bounds[1], minY = bounds[2], maxY = bounds[3];
        float imgW = maxX - minX;
        float imgH = maxY - minY;
        // 等比缩放，保证内容区域最大填满1x1宽或1x2高，不变形
        float scale = Math.min(1.0f / imgW, 1.0f / imgH);
        poseStack.pushPose();
        // 处理方块方向
        if (state.getBlock() instanceof BannerBlock) {
            float rot = state.getValue(BannerBlock.ROTATION) * 360.0F / 16.0F;
            poseStack.translate(0.5, 0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
        } else if (state.getBlock() instanceof WallBannerBlock) {
            Direction facing = state.getValue(WallBannerBlock.FACING);
            float rot = facing.toYRot();
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-rot));
            poseStack.translate(-0.5, 0.0, -0.5);
            float wallOffset = 0.0625F + 0.375F; // 0.4375F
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
        } else {
            poseStack.translate(0.5, 0, 0.5);
        }
        poseStack.scale(scale, scale, 0.01F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        // 顶点坐标居中处理，始终在[-0.5,0.5]x[0,1]，UV用裁剪后的minX/maxX/minY/maxY
        float x0 = -0.5f + (1.0f - imgW * scale) / 2f / scale;
        float x1 = 0.5f - (1.0f - imgW * scale) / 2f / scale;
        float y0 = (1.0f - imgH * scale) / 2f / scale;
        float y1 = 1.0f - (1.0f - imgH * scale) / 2f / scale;
        // 正面
        vertexConsumer.vertex(matrix, x0, y0, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y1, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y1, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y0, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, -1)
            .endVertex();
        // 背面
        vertexConsumer.vertex(matrix, x1, y0, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x1, y1, 0f)
            .color(255, 255, 255, 255)
            .uv(minX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y1, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, minY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        vertexConsumer.vertex(matrix, x0, y0, 0f)
            .color(255, 255, 255, 255)
            .uv(maxX, maxY)
            .overlayCoords(packedOverlay)
            .uv2(packedLight)
            .normal(normal, 0, 0, 1)
            .endVertex();
        poseStack.popPose();
    }
}
