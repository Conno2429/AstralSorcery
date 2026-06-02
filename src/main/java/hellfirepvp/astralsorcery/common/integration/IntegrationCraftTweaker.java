/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IntegrationCraftTweaker
 * Created by Jaredlll08
 * Date: 03.17.2021 / 15:36
 */
public class IntegrationCraftTweaker {

    // PORT (1.20.1): CraftTweaker integration STUBBED. The original registered two /ct dump
    // commands (astralConstellations / astralAltarTypes) through CraftTweaker's 1.16-era
    // CTCommandCollectionEvent + CraftTweakerAPI.logDump API, both of which were removed/rewritten
    // in CraftTweaker 14.x for 1.20.1. The dump commands are a non-essential dev convenience;
    // attachListeners is runtime-gated by Mods.CRAFTTWEAKER.executeIfPresent in CommonProxy.
    // Re-implement against the CraftTweaker 14.x command API in the integration phase.
    public static void attachListeners(IEventBus eventBus) {
        // no-op until the CraftTweaker dependency is wired in (see class note)
    }
}
