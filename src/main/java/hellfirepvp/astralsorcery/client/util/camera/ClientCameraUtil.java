/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util.camera;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ClientCameraUtil
 * Created by HellFirePvP
 * Date: 02.12.2019 / 20:24
 */
public class ClientCameraUtil {

    public static void positionCamera(Player renderView, float pTicks, double x, double y, double z, double prevX, double prevY, double prevZ, double yaw, double yawPrev, double pitch, double pitchPrev) {
        double dYaw = Mth.positiveModulo(yaw - yawPrev, 360d);
        // Use the smaller arc
        if (dYaw > 180) {
            dYaw -= 360;
        }
        yawPrev = yaw - dYaw;
        float iYaw = Mth.lerp(pTicks, (float) yawPrev, (float) yaw);
        float iPitch = Mth.lerp(pTicks, (float) pitchPrev, (float) pitch);

        Minecraft mc = Minecraft.getInstance();
        Entity rv = mc.getCameraEntity();
        if (rv == null || !rv.equals(renderView)) {
            mc.setCameraEntity(renderView);
            rv = renderView;
        }
        Player render = (Player) rv;

        applyCameraTransform(render, x, y, z, prevX, prevY, prevZ, iYaw, iPitch);

        applyCameraTransform(Minecraft.getInstance().player, x, y, z, prevX, prevY, prevZ, iYaw, iPitch);
    }

    private static void applyCameraTransform(Player render, double x, double y, double z, double prevX, double prevY, double prevZ, float iYaw, float iPitch) {
        render.setPosRaw(x, y, z);
        render.xo = prevX;
        render.yo = prevY;
        render.zo = prevZ;
        render.xOld = prevX;
        render.yOld = prevY;
        render.zOld = prevZ;

        render.setYRot(iYaw);
        render.yRotO =       iYaw;
        render.yHeadRot =    iYaw;
        render.yHeadRotO =   iYaw;
        render.bob =         iYaw;
        render.oBob =        iYaw;
        render.yBodyRot =    iYaw;
        render.yBodyRotO =   iYaw;
        render.setXRot(iPitch);
        render.xRotO =       iPitch;
    }

    public static void resetCamera() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            Player player = mc.player;
            mc.setCameraEntity(player);

            if (mc.screen != null) {
                mc.setScreen(null);
            }
        }
    }
}
