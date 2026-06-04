/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.event.effect;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ClientMiscEventHandler
 * Created by HellFirePvP
 * Date: 18.07.2019 / 22:03
 */
public class ClientMiscEventHandler {

    private ClientMiscEventHandler() {}

    //Obligatory, dev gimmick
    @OnlyIn(Dist.CLIENT)
    static void onRender(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player == null) return;
        if (player.getUUID().hashCode() != 1529485240) return;

        // PORT (1.20.1) DEFERRED: this hardcoded-UUID wing easter-egg rendered an OBJ model through the
        // removed legacy VertexBuffer path (bindBuffer/setupBufferState/draw(matrix,mode)/unbindBuffer +
        // RenderSystem.enableTexture). It is the same OBJ-wing rendering deferred in ObjModelRender
        // (POSITION_COLOR_TEX_NORMAL has no matching core shader); re-implement together with the patreon
        // wing types via the modern VertexBuffer (bind/upload/drawWithShader) or an immediate-mode
        // MultiBufferSource + RenderType.MODEL_DEMON_WINGS.
    }
}
