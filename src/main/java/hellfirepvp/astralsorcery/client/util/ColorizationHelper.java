/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util;

import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nonnull;
import java.awt.*;
import java.util.Optional;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ColorizationHelper
 * Created by HellFirePvP
 * Date: 24.09.2019 / 20:59
 */
public class ColorizationHelper {

    // PORT (1.20.1): the dominant-color extraction depends on RenderingUtils#getParticleTexture
    // (item/fluid atlas sprite lookup) which is part of the still-dropped particle/atlas render
    // subsystem, plus the reworked 1.20.1 TextureAtlasSprite#contents() pixel API. Until that
    // subsystem lands, getColor() returns empty and every consumer falls back to its default color
    // (.orElse(...)). When the render arm is ported, restore the ColorThief-based extraction here.

    private ColorizationHelper() {}

    @Nonnull
    public static Optional<Color> getColor(ItemStack stack) {
        return Optional.empty();
    }

    @Nonnull
    public static Optional<Color> getColor(FluidStack stack) {
        return Optional.empty();
    }

    public static PreparableReloadListener onReload() {
        return (barrier, resourceManager, prepProfiler, reloadProfiler, backgroundExecutor, gameExecutor) ->
                barrier.wait(Unit.INSTANCE).thenRunAsync(() -> {}, gameExecutor);
    }
}
