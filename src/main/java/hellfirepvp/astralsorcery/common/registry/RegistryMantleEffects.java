/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.constellation.mantle.MantleEffect;
import hellfirepvp.astralsorcery.common.constellation.mantle.effect.*;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.MantleEffectsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryMantleEffects
 * Created by HellFirePvP
 * Date: 17.02.2020 / 20:35
 */
public class RegistryMantleEffects {

    private RegistryMantleEffects() {}

    // PORT (1.20.1): RegistryPrimer flow removed; the custom registry
    // (RegistriesAS.REGISTRY_MANTLE_EFFECT, built in RegistryRegistries#buildRegistries) is
    // populated through RegisterEvent. MantleEffect self-sets its name (from its constellation)
    // via the ForgeRegistryEntry shim.
    private static RegisterEvent.RegisterHelper<MantleEffect> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryMantleEffects::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<MantleEffect>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_MANTLE_EFFECTS);
        event.register(key, helper -> {
            // PORT (1.20.1): Forge fires RegisterEvents alphabetically -> mantle_effect may fire before
            // constellations; ensure the ConstellationsAS holders are built first.
            RegistryConstellations.init();
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        AEVITAS = register(new MantleEffectAevitas());
        ARMARA = register(new MantleEffectArmara());
        BOOTES = register(new MantleEffectBootes());
        DISCIDIA = register(new MantleEffectDiscidia());
        EVORSIO = register(new MantleEffectEvorsio());
        FORNAX = register(new MantleEffectFornax());
        HOROLOGIUM = register(new MantleEffectHorologium());
        LUCERNA = register(new MantleEffectLucerna());
        MINERALIS = register(new MantleEffectMineralis());
        OCTANS = register(new MantleEffectOctans());
        PELOTRIO = register(new MantleEffectPelotrio());
        VICIO = register(new MantleEffectVicio());
    }

    private static <T extends MantleEffect> T register(T effect) {
        activeHelper.register(effect.getRegistryName(), effect);
        return effect;
    }
}
