package com.github.ysbbbbbb.kaleidoscopecookery.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 简化版悬挂灯笼串的抛物线悬链计算与按弧长均匀采样工具。
 * 所有返回坐标均相对于起点连接点 (0, 0, 0)。
 */
public final class LanternStringCurve {
    public static final float DEFAULT_LANTERN_SPACING = 1.25F;

    private final Vec3[] points;
    private final List<Vec3> lanternPositions;
    private final float totalLength;
    private final AABB localBounds;

    private LanternStringCurve(Vec3[] points, List<Vec3> lanternPositions, float totalLength, AABB localBounds) {
        this.points = points;
        this.lanternPositions = lanternPositions;
        this.totalLength = totalLength;
        this.localBounds = localBounds;
    }

    public static LanternStringCurve build(Vec3 delta) {
        return build(delta, DEFAULT_LANTERN_SPACING);
    }

    public static LanternStringCurve build(Vec3 delta, float spacing) {
        double dist = delta.length();
        double horizDist = Math.hypot(delta.x, delta.z);
        double sag = horizDist < 0.05 ? 0.0 : Math.min(2.4, horizDist * 0.12 + 0.15);

        int segments = Mth.clamp((int) Math.ceil(dist * 3.0), 8, 48);
        Vec3[] points = new Vec3[segments + 1];

        double minX = 0, minY = 0, minZ = 0;
        double maxX = 0, maxY = 0, maxZ = 0;

        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            double x = delta.x * t;
            double y = delta.y * t - 4.0 * sag * t * (1.0 - t);
            double z = delta.z * t;
            points[i] = new Vec3(x, y, z);

            if (x < minX) {
                minX = x;
            }
            if (y < minY) {
                minY = y;
            }
            if (z < minZ) {
                minZ = z;
            }
            if (x > maxX) {
                maxX = x;
            }
            if (y > maxY) {
                maxY = y;
            }
            if (z > maxZ) {
                maxZ = z;
            }
        }

        float[] segLengths = new float[segments];
        float totalLength = 0.0F;
        for (int i = 0; i < segments; i++) {
            segLengths[i] = (float) points[i].distanceTo(points[i + 1]);
            totalLength += segLengths[i];
        }

        List<Vec3> lanternPositions = sampleLanterns(points, segLengths, totalLength, spacing);
        // 向下多留 1 格以包住垂挂的灯笼模型
        AABB localBounds = new AABB(minX, minY - 1, minZ, maxX, maxY, maxZ);
        return new LanternStringCurve(points, lanternPositions, totalLength, localBounds);
    }

    private static List<Vec3> sampleLanterns(Vec3[] points, float[] segLengths, float totalLength, float spacing) {
        List<Vec3> result = new ArrayList<>();
        if (totalLength < 0.4F) {
            return result;
        }

        int count = (int) Math.floor(totalLength / spacing);
        float startOffset;
        if (count <= 0) {
            // 较短但合法的连接，在中点挂 1 个小灯笼
            count = 1;
            startOffset = totalLength * 0.5F;
        } else {
            startOffset = (totalLength - (count - 1) * spacing) * 0.5F;
        }

        float distToNext = startOffset;
        for (int i = 0; i < segLengths.length && result.size() < count; i++) {
            float segLen = segLengths[i];
            while (distToNext <= segLen && result.size() < count) {
                float localT = segLen > 1.0E-6F ? distToNext / segLen : 0.0F;
                result.add(points[i].lerp(points[i + 1], localT));
                distToNext += spacing;
            }
            distToNext -= segLen;
        }
        return result;
    }

    public Vec3[] getPoints() {
        return points;
    }

    public List<Vec3> getLanternPositions() {
        return lanternPositions;
    }

    public float getTotalLength() {
        return totalLength;
    }

    public AABB getLocalBounds() {
        return localBounds;
    }
}
