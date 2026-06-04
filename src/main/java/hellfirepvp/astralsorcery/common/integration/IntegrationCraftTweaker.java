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

    // The core CraftTweaker integration — the recipe managers exposing AltarManager / InfusionManager
    // / WellManager / BlockTransmutationManager / LiquidInteractionManager to ZenScript — is live (the
    // crt/* @ZenRegister classes, auto-discovered by CraftTweaker; no wiring needed here).
    //
    // attachListeners only ever registered two OPTIONAL /ct dump dev-commands (astralConstellations /
    // astralAltarTypes) via CraftTweaker's 1.16-era CTCommandCollectionEvent + CraftTweakerAPI.logDump.
    // Both were removed in CraftTweaker 14.x; the replacement requires a full @CraftTweakerPlugin with
    // manageCommands(ICommandRegistrationHandler) building raw Brigadier commands — disproportionate for
    // two log dumps. Left as a no-op (runtime-gated by Mods.CRAFTTWEAKER.executeIfPresent in CommonProxy);
    // re-add via a CraftTweaker plugin only if the dump commands are wanted.
    public static void attachListeners(IEventBus eventBus) {
        // no-op: dump commands deferred (see class note); the recipe managers are the live integration
    }
}
