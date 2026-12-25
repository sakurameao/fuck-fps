package com.yuchao.blockcull;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.tacz.guns.client.model.bedrock.BedrockVertex;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Allocation-free cube emit that skips the faces hidden by BeCubeMask. */
public final class BeCubeEmit {

    private BeCubeEmit() {
    }

    public static void emit(PoseStack.Pose pose, VertexConsumer consumer, BedrockPolygon[] polygons, int mask,
                            int light, int overlay, float red, float green, float blue, float alpha) {
        if (polygons == null) {
            return;
        }
        Matrix4f m = pose.m_252922_();
        Matrix3f n = pose.m_252943_();
        float m00 = m.m00(), m01 = m.m01(), m02 = m.m02();
        float m10 = m.m10(), m11 = m.m11(), m12 = m.m12();
        float m20 = m.m20(), m21 = m.m21(), m22 = m.m22();
        float m30 = m.m30(), m31 = m.m31(), m32 = m.m32();
        float n00 = n.m00(), n01 = n.m01(), n02 = n.m02();
        float n10 = n.m10(), n11 = n.m11(), n12 = n.m12();
        float n20 = n.m20(), n21 = n.m21(), n22 = n.m22();

        for (int i = 0; i < polygons.length; i++) {
            if ((mask & (1 << i)) != 0) {
                continue;
            }
            BedrockPolygon polygon = polygons[i];
            if (polygon == null || polygon.vertices == null) {
                continue;
            }
            Vector3f nl = polygon.normal;
            float nx = n00 * nl.x + n10 * nl.y + n20 * nl.z;
            float ny = n01 * nl.x + n11 * nl.y + n21 * nl.z;
            float nz = n02 * nl.x + n12 * nl.y + n22 * nl.z;
            for (BedrockVertex vertex : polygon.vertices) {
                float x = vertex.pos.x() * 0.0625f;
                float y = vertex.pos.y() * 0.0625f;
                float z = vertex.pos.z() * 0.0625f;
                float px = m00 * x + m10 * y + m20 * z + m30;
                float py = m01 * x + m11 * y + m21 * z + m31;
                float pz = m02 * x + m12 * y + m22 * z + m32;
                consumer.m_5954_(px, py, pz, red, green, blue, alpha, vertex.u, vertex.v,
                        overlay, light, nx, ny, nz);
            }
        }
    }
}
