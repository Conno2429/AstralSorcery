/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import hellfirepvp.astralsorcery.client.resource.AssetLoader;
import hellfirepvp.astralsorcery.client.util.obj.WavefrontObject;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ObjModelRender
 * Created by HellFirePvP
 * Date: 05.04.2020 / 10:59
 */
public class ObjModelRender {

    private static WavefrontObject crystalModel;

    // PORT (1.20.1): the legacy GL matrix stack (RenderSystem.pushMatrix/loadIdentity/multMatrix)
    // is gone. The crystal model now bakes the PoseStack matrix into its vertices directly
    // (WavefrontObject#render(PoseStack.Pose, VertexConsumer)).
    public static void renderCrystal(PoseStack renderStack, VertexConsumer buf, Runnable drawFn) {
        if (crystalModel == null) {
            crystalModel = AssetLoader.loadObjModel(AssetLoader.ModelLocation.OBJ, "crystal");
        }
        crystalModel.render(renderStack.last(), buf);
        drawFn.run();
    }

    // PORT (1.20.1) DEFERRED: the wing renderers use the removed legacy VertexBuffer API
    // (bindBuffer/setupBufferState/draw(matrix,mode)/unbindBuffer). These are only needed by the
    // OBJ-model patreon types (CelestialWings/WraithWings), which are still OUT. Re-implement with
    // the modern VertexBuffer (bind/upload/drawWithShader) when those types land.
    /*
    private static WavefrontObject celestialWingsModel;
    private static VertexBuffer vboCelestialWings;

    private static WavefrontObject wraithWingsModel;
    private static VertexBuffer wraithWingsBones, wraithWingsWing;

    public static void renderCelestialWings(MatrixStack renderStack) {
        if (celestialWingsModel == null) {
            celestialWingsModel = AssetLoader.loadObjModel(AssetLoader.ModelLocation.OBJ, "celestial_wings");
        }
        if (vboCelestialWings == null) {
            int[] lightGray = new int[] { 178, 178, 178, 255 };
            BufferDecoratorBuilder.withColor((r, g, b, a) -> lightGray)
                    .decorate(Tessellator.getInstance().getBuffer(),
                            (BufferBuilder decorated) -> vboCelestialWings = celestialWingsModel.batch(decorated));
        }
        vboCelestialWings.bindBuffer();
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.setupBufferState(0L);
        vboCelestialWings.draw(renderStack.getLast().getMatrix(), celestialWingsModel.getGLDrawingMode());
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.clearBufferState();
        VertexBuffer.unbindBuffer();
    }

    public static void renderWraithWings(MatrixStack renderStack) {
        if (wraithWingsModel == null) {
            wraithWingsModel = AssetLoader.loadObjModel(AssetLoader.ModelLocation.OBJ, "wraith_wings");
        }

        if (wraithWingsBones == null) {
            int[] gray = new int[] { 77, 77, 77, 255 };
            BufferDecoratorBuilder.withColor((r, g, b, a) -> gray)
                    .decorate(Tessellator.getInstance().getBuffer(),
                            (BufferBuilder decorated) -> wraithWingsBones = wraithWingsModel.batchOnly(decorated, "Bones"));
        }
        if (wraithWingsWing == null) {
            int[] black = new int[] { 0, 0, 0, 255 };
            BufferDecoratorBuilder.withColor((r, g, b, a) -> black)
                    .decorate(Tessellator.getInstance().getBuffer(),
                            (BufferBuilder decorated) -> wraithWingsWing = wraithWingsModel.batchOnly(decorated, "Wing"));
        }

        wraithWingsBones.bindBuffer();
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.setupBufferState(0L);
        wraithWingsBones.draw(renderStack.getLast().getMatrix(), wraithWingsModel.getGLDrawingMode());
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.clearBufferState();
        VertexBuffer.unbindBuffer();

        wraithWingsWing.bindBuffer();
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.setupBufferState(0L);
        wraithWingsWing.draw(renderStack.getLast().getMatrix(), wraithWingsModel.getGLDrawingMode());
        RenderTypesAS.POSITION_COLOR_TEX_NORMAL.clearBufferState();
        VertexBuffer.unbindBuffer();
    }
    */
}
