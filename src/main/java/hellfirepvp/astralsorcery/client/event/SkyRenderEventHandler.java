/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.event;

import hellfirepvp.astralsorcery.client.ClientScheduler;
import hellfirepvp.astralsorcery.client.data.config.entry.RenderingConfig;
import hellfirepvp.astralsorcery.client.sky.ChainingSkyRenderer;
import hellfirepvp.astralsorcery.common.constellation.SkyHandler;
import hellfirepvp.astralsorcery.common.constellation.world.WorldContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.fml.LogicalSide;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: SkyRenderEventHandler
 * Created by HellFirePvP
 * Date: 12.01.2020 / 22:16
 *
 * PORT (1.20.1): Forge removed ISkyRenderHandler and DimensionSpecialEffects#get/setSkyRenderHandler,
 * so the old "inject a ChainingSkyRenderer into the dimension's sky handler" approach (driven by
 * RenderWorldLastEvent) is gone. The Astral sky is now drawn additively from RenderLevelStageEvent at
 * the AFTER_SKY stage. The fog tint moved from EntityViewRenderEvent.FogColors to
 * ViewportEvent.ComputeFogColor (same getters/setters).
 */
public class SkyRenderEventHandler {

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel world = mc.level;
        if (world == null || world.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) {
            return;
        }
        String strDimKey = world.dimension().location().toString();
        if (!RenderingConfig.CONFIG.dimensionsWithSkyRendering.get().contains(strDimKey)) {
            return;
        }
        ChainingSkyRenderer.render((int) ClientScheduler.getClientTick(), event.getPartialTick(), event.getPoseStack(), world, mc);
    }

    public static void onFog(ViewportEvent.ComputeFogColor event) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world != null) {
            String strDimKey = world.dimension().location().toString();
            if (world.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL &&
                    RenderingConfig.CONFIG.dimensionsWithSkyRendering.get().contains(strDimKey) &&
                    !RenderingConfig.CONFIG.dimensionsWithOnlyConstellationRendering.get().contains(strDimKey)) {

                WorldContext ctx = SkyHandler.getContext(world, LogicalSide.CLIENT);

                if (ctx != null && ctx.getCelestialEventHandler().getSolarEclipse().isActiveNow()) {
                    float perc = ctx.getCelestialEventHandler().getSolarEclipsePercent();
                    perc = 0.05F + (perc * 0.95F);

                    event.setRed(event.getRed() * perc);
                    event.setGreen(event.getGreen() * perc);
                    event.setBlue(event.getBlue() * perc);
                }
            }
        }
    }

}
