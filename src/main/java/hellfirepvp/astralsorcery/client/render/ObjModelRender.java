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

    // PORT (1.20.1): the legacy VertexBuffer wing renderers (bindBuffer/setupBufferState/
    // draw(matrix,mode)/unbindBuffer) are gone. Reimplemented immediate-mode like renderCrystal:
    // the caller supplies a VertexConsumer (from the player-render MultiBufferSource, set up with
    // the MODEL_*_WINGS RenderType) and we bake the PoseStack matrix + flat tint into the vertices.
    private static WavefrontObject celestialWingsModel;
    private static WavefrontObject wraithWingsModel;

    public static void renderCelestialWings(PoseStack renderStack, VertexConsumer buf) {
        if (celestialWingsModel == null) {
            celestialWingsModel = AssetLoader.loadObjModel(AssetLoader.ModelLocation.OBJ, "celestial_wings");
        }
        celestialWingsModel.render(renderStack.last(), buf, 178, 178, 178, 255);
    }

    public static void renderWraithWings(PoseStack renderStack, VertexConsumer buf) {
        if (wraithWingsModel == null) {
            wraithWingsModel = AssetLoader.loadObjModel(AssetLoader.ModelLocation.OBJ, "wraith_wings");
        }
        wraithWingsModel.renderOnly(renderStack.last(), buf, 77, 77, 77, 255, "Bones");
        wraithWingsModel.renderOnly(renderStack.last(), buf, 0, 0, 0, 255, "Wing");
    }
}
