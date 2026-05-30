/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import hellfirepvp.astralsorcery.client.ClientScheduler;
import hellfirepvp.astralsorcery.client.lib.RenderTypesAS;
import hellfirepvp.astralsorcery.client.resource.SpriteSheetResource;
import hellfirepvp.astralsorcery.client.util.draw.RenderInfo;
import hellfirepvp.astralsorcery.common.util.data.Vector3;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.awt.*;
import java.util.Random;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RenderingDrawUtils
 * Created by HellFirePvP
 * Date: 27.05.2019 / 22:27
 *
 * 1.20.1 port note: REDUCED to the immediate-mode vertex render helpers the
 * VFX classes consume (renderFacing*VB, renderTexturedCube*, renderLightRayFan,
 * renderAngleRotatedTexturedRectVB). The Font/tooltip half (renderString*,
 * renderStringAt, drawInfoStar, renderTooltip*, renderBlueTooltip*,
 * drawGradientRect) was dropped pending the Font/GuiGraphics brick — it also
 * referenced the dropped RenderingUtils.renderItemStackGUI. Re-add it with the
 * GUI screen layer.
 */
public class RenderingDrawUtils {

    private static final Random rand = new Random();

    public static void renderLightRayFan(PoseStack renderStack, MultiBufferSource buffer, Color color, long seed, int minScale, float scale, int count) {
        rand.setSeed(seed);

        float f1 = ClientScheduler.getClientTick() / 400.0F;
        float f2 = 0.0F;
        int alpha = (int) (255.0F * (1.0F - f2));

        VertexConsumer vb = buffer.getBuffer(RenderTypesAS.EFFECT_LIGHTRAY_FAN);

        renderStack.pushPose();
        for (int i = 0; i < count; i++) {
            renderStack.pushPose();
            renderStack.mulPose(Axis.XP.rotationDegrees(rand.nextFloat() * 360.0F));
            renderStack.mulPose(Axis.YP.rotationDegrees(rand.nextFloat() * 360.0F));
            renderStack.mulPose(Axis.ZP.rotationDegrees(rand.nextFloat() * 360.0F));
            renderStack.mulPose(Axis.XP.rotationDegrees(rand.nextFloat() * 360.0F));
            renderStack.mulPose(Axis.YP.rotationDegrees(rand.nextFloat() * 360.0F));
            renderStack.mulPose(Axis.ZP.rotationDegrees(rand.nextFloat() * 360.0F + f1 * 360.0F));
            Matrix4f matr = renderStack.last().pose();

            float fa = rand.nextFloat() * 20.0F + 5.0F + f2 * 10.0F;
            float f4 = rand.nextFloat() * 2.0F + 1.0F + f2 * 2.0F;
            fa /= 30.0F / (Math.min(minScale, 10 * scale) / 10.0F);
            f4 /= 30.0F / (Math.min(minScale, 10 * scale) / 10.0F);

            vb.vertex(matr, 0F,      0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, 0F,      0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, -0.7F * f4, fa, -0.5F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();
            vb.vertex(matr,  0.7F * f4, fa, -0.5F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();
            vb.vertex(matr, 0F,     0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, 0F,     0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, 0.7F * f4, fa, -0.5F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();
            vb.vertex(matr, 0F,        fa,    1F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();
            vb.vertex(matr, 0F,      0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, 0F,      0F, 0F)        .color(color.getRed(), color.getGreen(), color.getBlue(), alpha).endVertex();
            vb.vertex(matr, 0F,         fa,    1F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();
            vb.vertex(matr, -0.7F * f4, fa, -0.5F * f4).color(color.getRed(), color.getGreen(), color.getBlue(), 0).endVertex();

            renderStack.popPose();
        }
        renderStack.popPose();

        RenderingUtils.refreshDrawing(vb, RenderTypesAS.EFFECT_LIGHTRAY_FAN);
    }

    public static void renderFacingFullQuadVB(VertexConsumer vb, PoseStack renderStack, double px, double py, double pz, float scale, float angle, int r, int g, int b, int alpha) {
        renderFacingQuadVB(vb, renderStack, px, py, pz, scale, angle, 0F, 0F, 1F, 1F, r, g, b, alpha);
    }

    public static void renderFacingSpriteVB(VertexConsumer vb, PoseStack renderStack, double px, double py, double pz, float scale, float angle, SpriteSheetResource sprite, long spriteTick, int r, int g, int b, int alpha) {
        Tuple<Float, Float> uv = sprite.getUVOffset(spriteTick);
        renderFacingQuadVB(vb, renderStack, px, py, pz, scale, angle, uv.getA(), uv.getB(), sprite.getULength(), sprite.getVLength(), r, g, b, alpha);
    }

    public static void renderFacingQuadVB(VertexConsumer vb, PoseStack renderStack, double px, double py, double pz, float scale, float angle, float u, float v, float uLength, float vLength, int r, int g, int b, int alpha) {
        Vector3 pos = new Vector3(px, py, pz);

        RenderInfo ri = RenderInfo.getInstance();
        Camera ari = ri.getARI();

        float arX =  ri.getRotationX();
        float arZ =  ri.getRotationZ();
        float arYZ = ri.getRotationYZ();
        float arXY = ri.getRotationXY();
        float arXZ = ri.getRotationXZ();

        Vec3 view = ari.getPosition();
        Vector3f look = ari.getLookVector();

        Vector3 iPos = new Vector3(view);
        Vector3 v1 = new Vector3(-arX * scale - arYZ * scale, -arXZ * scale, -arZ * scale - arXY * scale);
        Vector3 v2 = new Vector3(-arX * scale + arYZ * scale,  arXZ * scale, -arZ * scale + arXY * scale);
        Vector3 v3 = new Vector3( arX * scale + arYZ * scale,  arXZ * scale,  arZ * scale + arXY * scale);
        Vector3 v4 = new Vector3( arX * scale - arYZ * scale, -arXZ * scale,  arZ * scale - arXY * scale);
        if (angle != 0.0F) {
            float cAngle = Mth.cos(angle * 0.5F);
            float cAngleSq = cAngle * cAngle;

            Vector3 vAngle = new Vector3(
                    Mth.sin(angle * 0.5F) * look.x(),
                    Mth.sin(angle * 0.5F) * look.y(),
                    Mth.sin(angle * 0.5F) * look.z());

            v1 = vAngle.clone()
                    .multiply(2 * v1.dot(vAngle))
                    .add(v1.clone().multiply(cAngleSq - vAngle.dot(vAngle)))
                    .add(vAngle.clone().crossProduct(v1.clone().multiply(2 * cAngle)));
            v2 = vAngle.clone()
                    .multiply(2 * v2.dot(vAngle))
                    .add(v2.clone().multiply(cAngleSq - vAngle.dot(vAngle)))
                    .add(vAngle.clone().crossProduct(v2.clone().multiply(2 * cAngle)));
            v3 = vAngle.clone()
                    .multiply(2 * v3.dot(vAngle))
                    .add(v3.clone().multiply(cAngleSq - vAngle.dot(vAngle)))
                    .add(vAngle.clone().crossProduct(v3.clone().multiply(2 * cAngle)));
            v4 = vAngle.clone()
                    .multiply(2 * v4.dot(vAngle))
                    .add(v4.clone().multiply(cAngleSq - vAngle.dot(vAngle)))
                    .add(vAngle.clone().crossProduct(v4.clone().multiply(2 * cAngle)));
        }

        Matrix4f matr = renderStack.last().pose();
        pos.clone().add(v1).subtract(iPos).drawPos(matr, vb).color(r, g, b, alpha).uv(u + uLength, v + vLength).endVertex();
        pos.clone().add(v2).subtract(iPos).drawPos(matr, vb).color(r, g, b, alpha).uv(u + uLength, v).endVertex();
        pos.clone().add(v3).subtract(iPos).drawPos(matr, vb).color(r, g, b, alpha).uv(u, v ).endVertex();
        pos.clone().add(v4).subtract(iPos).drawPos(matr, vb).color(r, g, b, alpha).uv(u, v + vLength).endVertex();
    }

    public static void renderTexturedCubeCentralColorLighted(VertexConsumer buf, PoseStack renderStack,
                                                             float u, float v, float uLength, float vLength,
                                                             int r, int g, int b, int a,
                                                             int combinedLight) {

        Matrix4f matr = renderStack.last().pose();

        buf.vertex(matr, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();

        buf.vertex(matr, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();

        buf.vertex(matr, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();

        buf.vertex(matr,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();

        buf.vertex(matr,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();

        buf.vertex(matr, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).uv2(combinedLight).endVertex();
        buf.vertex(matr,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).uv2(combinedLight).endVertex();
        buf.vertex(matr, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).uv2(combinedLight).endVertex();
    }

    public static void renderTexturedCubeCentralColorNormal(PoseStack renderStack, VertexConsumer vb,
                                                            float u, float v, float uLength, float vLength,
                                                            int r, int g, int b, int a,
                                                            Matrix3f normalMatr) {

        Matrix4f offset = renderStack.last().pose();
        vb.vertex(offset, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();

        vb.vertex(offset, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();

        vb.vertex(offset, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();

        vb.vertex(offset,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();

        vb.vertex(offset,  0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F, -0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F, -0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();

        vb.vertex(offset, -0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F, -0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset,  0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u + uLength, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
        vb.vertex(offset, -0.5F,  0.5F,  0.5F).color(r, g, b, a).uv(u, v + vLength).normal(normalMatr, 0, 0, 0).endVertex();
    }

    public static void renderAngleRotatedTexturedRectVB(VertexConsumer vb, PoseStack renderStack, Vector3 renderOffset, Vector3 axis, float angleRad, float scale, float u, float v, float uLength, float vLength, int r, int g, int b, int a) {
        Vector3 renderStart = axis.clone().perpendicular().rotate(angleRad, axis).normalize();
        Matrix4f matr = renderStack.last().pose();

        Vector3 vec = renderStart.clone().rotate(Math.toRadians(90), axis).normalize().multiply(scale).add(renderOffset);
        vec.drawPos(matr, vb).color(r, g, b, a).uv(u, v + vLength).endVertex();

        vec = renderStart.clone().multiply(-1).normalize().multiply(scale).add(renderOffset);
        vec.drawPos(matr, vb).color(r, g, b, a).uv(u + uLength, v + vLength).endVertex();

        vec = renderStart.clone().rotate(Math.toRadians(270), axis).normalize().multiply(scale).add(renderOffset);
        vec.drawPos(matr, vb).color(r, g, b, a).uv(u + uLength, v).endVertex();

        vec = renderStart.clone().normalize().multiply(scale).add(renderOffset);
        vec.drawPos(matr, vb).color(r, g, b, a).uv(u, v).endVertex();
    }

}
