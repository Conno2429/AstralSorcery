/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.ImmutableTriple;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IntegrationCurios
 * Created by HellFirePvP
 * Date: 12.08.2019 / 06:50
 */
public class IntegrationCurios {

    // PORT (1.20.1): Curios integration STUBBED to keep the build self-contained — the Curios
    // compileOnly dep (top.theillusivec4.curios:curios-forge:*+1.20.1) is intentionally not yet
    // enabled, and the Curios 5.x API dropped CuriosApi#getCuriosHelper(). Both entry points are
    // runtime-gated by Mods.CURIOS.executeIfPresent in CommonProxy, so absent Curios these never
    // run. Re-implement against the real API in the integration phase: initIMC registers the
    // NECKLACE slot via InterModComms, getCurio finds an equipped curio matching the predicate.
    public static void initIMC() {
        // no-op until the Curios dependency is wired in (see class note)
    }

    public static Optional<ImmutableTriple<String, Integer, ItemStack>> getCurio(Player player, Predicate<ItemStack> match) {
        return Optional.empty();
    }

}
