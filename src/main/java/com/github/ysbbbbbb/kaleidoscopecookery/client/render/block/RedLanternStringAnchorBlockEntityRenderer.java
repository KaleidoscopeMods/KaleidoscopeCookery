package com.github.ysbbbbbb.kaleidoscopecookery.client.render.block;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.RedLanternStringAnchorBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.client.model.RedLanternModel;
import com.github.ysbbbbbb.kaleidoscopecookery.util.LanternStringCurve;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.List;

public class RedLanternStringAnchorBlockEntityRenderer implements BlockEntityRenderer<RedLanternStringAnchorBlockEntity> {
    private static final ResourceLocation LANTERN_TEXTURE = ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "textures/entity/red_lantern.png");

    private static final float ROPE_HALF_WIDTH = 0.05F;
    private static final float LANTERN_SCALE = 1F;

    private final RedLanternModel lanternModel;

    public RedLanternStringAnchorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.lanternModel = new RedLanternModel(context.bakeLayer(RedLanternModel.LAYER_LOCATION));
    }

    @Override
    public boolean shouldRenderOffScreen(RedLanternStringAnchorBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(RedLanternStringAnchorBlockEntity blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }

    @Override
    public void render(RedLanternStringAnchorBlockEntity anchor, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = anchor.getLevel();
        if (level == null || anchor.getOutgoing().isEmpty()) {
            return;
        }

        Vec3 offset = anchor.getAttachOffset();
        Vec3 startWorld = anchor.getWorldAttachPoint();
        float time = level.getGameTime() + partialTick;
        float rainLevel = level.getRainLevel(partialTick);
        float thunderLevel = level.getThunderLevel(partialTick);

        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);

        for (RedLanternStringAnchorBlockEntity.OutgoingConnection conn : anchor.getOutgoing()) {
            LanternStringCurve curve = conn.getOrComputeCurve(level, startWorld);
            this.renderLeashRope(level, startWorld, curve.getPoints(), poseStack, buffer);
            this.renderLanterns(curve.getLanternPositions(), time, rainLevel, thunderLevel, poseStack, buffer, packedOverlay);
        }

        poseStack.popPose();
    }

    /**
     * 用原版拴绳 RenderType.leash()（TRIANGLE_STRIP）绘制交叉双面悬链绳索。
     * 每条带首尾加退化顶点，保证多条连接共用同一个 buffer 时绝不互相拉丝。
     */
    private void renderLeashRope(Level level, Vec3 startWorld, Vec3[] points, PoseStack poseStack, MultiBufferSource buffer) {
        if (points.length < 2) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.leash());
        Matrix4f matrix = poseStack.last().pose();

        int[] lights = new int[points.length];
        float[] sideXs = new float[points.length];
        float[] sideZs = new float[points.length];

        for (int i = 0; i < points.length; i++) {
            lights[i] = LevelRenderer.getLightColor(level, BlockPos.containing(startWorld.add(points[i])));
            Vec3 pPrev = points[Math.max(0, i - 1)];
            Vec3 pNext = points[Math.min(points.length - 1, i + 1)];
            float dx = (float) (pNext.x - pPrev.x);
            float dz = (float) (pNext.z - pPrev.z);
            float sq = dx * dx + dz * dz;
            if (sq > 1.0E-6F) {
                float invHoriz = Mth.invSqrt(sq);
                sideXs[i] = dz * invHoriz * ROPE_HALF_WIDTH;
                sideZs[i] = -dx * invHoriz * ROPE_HALF_WIDTH;
            } else {
                sideXs[i] = ROPE_HALF_WIDTH;
                sideZs[i] = 0.0F;
            }
        }

        // 条带 1：水平展宽
        emitLeashStrip(consumer, matrix, points, lights, sideXs, null, sideZs);
        // 条带 2：竖直展宽（与条带 1 交叉成十字截面）
        emitLeashStrip(consumer, matrix, points, lights, null, ROPE_HALF_WIDTH, null);
    }

    private static void emitLeashStrip(
            VertexConsumer consumer, Matrix4f matrix,
            Vec3[] points, int[] lights,
            @Nullable float[] oxArr,
            @Nullable Float fixedOy,
            @Nullable float[] ozArr
    ) {
        for (int i = 0; i < points.length; i++) {
            float px = (float) points[i].x;
            float py = (float) points[i].y;
            float pz = (float) points[i].z;
            float ox = oxArr != null ? oxArr[i] : 0.0F;
            float oy = fixedOy != null ? fixedOy : 0.0F;
            float oz = ozArr != null ? ozArr[i] : 0.0F;

            // 原版拴绳风格：黄褐色交错条纹
            float shade = (i & 1) == 0 ? 1.0F : 0.72F;
            float r = 0.62F * shade;
            float g = 0.48F * shade;
            float b = 0.28F * shade;
            int light = lights[i];

            if (i == 0) {
                // 开头退化顶点，断开与上一条 strip 的连接
                consumer.addVertex(matrix, px - ox, py - oy, pz - oz).setColor(r, g, b, 1.0F).setLight(light);
            }
            consumer.addVertex(matrix, px - ox, py - oy, pz - oz).setColor(r, g, b, 1.0F).setLight(light);
            consumer.addVertex(matrix, px + ox, py + oy, pz + oz).setColor(r, g, b, 1.0F).setLight(light);
            if (i == points.length - 1) {
                // 结尾退化顶点，断开与下一条 strip 的连接
                consumer.addVertex(matrix, px + ox, py + oy, pz + oz).setColor(r, g, b, 1.0F).setLight(light);
            }
        }
    }

    private void renderLanterns(List<Vec3> positions, float time, float rainLevel, float thunderLevel,
                                PoseStack poseStack, MultiBufferSource buffer, int packedOverlay) {
        if (positions.isEmpty()) {
            return;
        }

        float swayZAmplitude = 2.5F + rainLevel * 5.0F + thunderLevel * 7.5F;
        float gustAmplitude = rainLevel * 1.5F + thunderLevel * 3.0F;
        float swayXAmplitude = 0.8F + rainLevel * 2.2F + thunderLevel * 3.5F;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(LANTERN_TEXTURE));
        for (int i = 0; i < positions.size(); i++) {
            Vec3 pos = positions.get(i);
            float swayZ = Mth.sin(time * 0.06F + i * 1.3F) * swayZAmplitude
                          + Mth.sin(time * 0.13F + i * 2.1F) * gustAmplitude;
            float swayX = Mth.cos(time * 0.05F + i * 1.7F) * swayXAmplitude;

            poseStack.pushPose();
            poseStack.translate(pos.x, pos.y, pos.z);
            poseStack.mulPose(Axis.ZP.rotationDegrees(swayZ));
            poseStack.mulPose(Axis.XP.rotationDegrees(swayX));
            poseStack.scale(LANTERN_SCALE, LANTERN_SCALE, LANTERN_SCALE);
            // Java 实体模型 Y 轴向下，需要旋转 180 度翻正
            // 并将挂环顶部对齐到绳索点
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.translate(0.0, -8.5 / 16.0, 0.0);

            this.lanternModel.renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, packedOverlay, -1);
            poseStack.popPose();
        }
    }
}
