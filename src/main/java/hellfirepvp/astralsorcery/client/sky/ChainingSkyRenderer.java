/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import hellfirepvp.astralsorcery.client.data.config.entry.RenderingConfig;
import hellfirepvp.astralsorcery.client.sky.astral.AstralSkyRenderer;
import hellfirepvp.astralsorcery.client.util.Blending;
import hellfirepvp.astralsorcery.common.event.EventFlags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ChainingSkyRenderer
 * Created by HellFirePvP
 * Date: 13.01.2020 / 19:48
 *
 * PORT (1.20.1): was an {@code ISkyRenderHandler} that chained to the dimension's pre-existing sky handler
 * (saving/restoring it around a vanilla {@code worldRenderer.renderSky} call). Forge removed
 * ISkyRenderHandler together with {@code DimensionSpecialEffects#get/setSkyRenderHandler}, so that
 * delegate model no longer exists. This is now a static dispatcher invoked by
 * {@link hellfirepvp.astralsorcery.client.event.SkyRenderEventHandler} at the RenderLevelStageEvent
 * AFTER_SKY stage: the vanilla sky has already drawn, so the "render the wrapped sky" branches collapse
 * to drawing the Astral overlay on top. (Suppressing vanilla sun/moon/stars for full-sky dimensions
 * would require a custom DimensionSpecialEffects#renderSky override; deferred.)
 */
public class ChainingSkyRenderer {

    private ChainingSkyRenderer() {}

    public static void render(int ticks, float partialTicks, PoseStack renderStack, ClientLevel world, Minecraft mc) {
        EventFlags.SKY_RENDERING.executeWithFlag(() -> {
            String dim = world.dimension().location().toString();
            if (RenderingConfig.CONFIG.dimensionsWithOnlyConstellationRendering.get().contains(dim)) {
                renderConstellations(world, renderStack, partialTicks);
            } else {
                AstralSkyRenderer.INSTANCE.render(ticks, partialTicks, renderStack, world, mc);
            }
        });
    }

    private static void renderConstellations(ClientLevel world, PoseStack renderStack, float pTicks) {
        RenderSystem.enableBlend();
        Blending.ADDITIVE_ALPHA.apply();
        RenderSystem.depthMask(false);
        float alphaSubRain = 1.0F - world.getRainLevel(pTicks);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alphaSubRain);

        renderStack.pushPose();
        renderStack.mulPose(Axis.XP.rotationDegrees(180));
        AstralSkyRenderer.renderConstellationsSky(world, renderStack, pTicks);
        renderStack.popPose();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.depthMask(true);
        Blending.DEFAULT.apply();
        RenderSystem.disableBlend();
    }
}
