/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.constellation.IWeakConstellation;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffect;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffectProvider;
import hellfirepvp.astralsorcery.common.constellation.effect.aoe.*;
import hellfirepvp.astralsorcery.common.lib.ConstellationsAS;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.util.block.ILocatable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import javax.annotation.Nullable;
import java.util.function.Function;

import static hellfirepvp.astralsorcery.common.lib.ConstellationEffectsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryConstellationEffects
 * Created by HellFirePvP
 * Date: 27.07.2019 / 15:09
 */
public class RegistryConstellationEffects {

    private RegistryConstellationEffects() {}

    // PORT (1.20.1): RegistryPrimer flow removed; the custom registry
    // (RegistriesAS.REGISTRY_CONSTELLATION_EFFECT, built in RegistryRegistries#buildRegistries) is
    // populated through RegisterEvent. ConstellationEffectProvider self-sets its name (from its
    // constellation) via the ForgeRegistryEntry shim.
    private static RegisterEvent.RegisterHelper<ConstellationEffectProvider> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryConstellationEffects::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<ConstellationEffectProvider>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_CONSTELLATION_EFFECTS);
        event.register(key, helper -> {
            // PORT (1.20.1): Forge fires RegisterEvents alphabetically -> constellation_effect fires
            // before constellations; ensure the ConstellationsAS holders are built first.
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
        AEVITAS    = register(makeProvider(ConstellationsAS.aevitas,    CEffectAevitas::new));
        ARMARA     = register(makeProvider(ConstellationsAS.armara,     CEffectArmara::new));
        BOOTES     = register(makeProvider(ConstellationsAS.bootes,     CEffectBootes::new));
        DISCIDIA   = register(makeProvider(ConstellationsAS.discidia,   CEffectDiscidia::new));
        EVORSIO    = register(makeProvider(ConstellationsAS.evorsio,    CEffectEvorsio::new));
        FORNAX     = register(makeProvider(ConstellationsAS.fornax,     CEffectFornax::new));
        HOROLOGIUM = register(makeProvider(ConstellationsAS.horologium, CEffectHorologium::new));
        LUCERNA    = register(makeProvider(ConstellationsAS.lucerna,    CEffectLucerna::new));
        MINERALIS  = register(makeProvider(ConstellationsAS.mineralis,  CEffectMineralis::new));
        OCTANS     = register(makeProvider(ConstellationsAS.octans,     CEffectOctans::new));
        PELOTRIO   = register(makeProvider(ConstellationsAS.pelotrio,   CEffectPelotrio::new));
        VICIO      = register(makeProvider(ConstellationsAS.vicio,      CEffectVicio::new));
    }

    private static ConstellationEffectProvider makeProvider(IWeakConstellation cst, Function<ILocatable, ? extends ConstellationEffect> effectProvider) {
        return new ConstellationEffectProvider(cst) {
            @Override
            public ConstellationEffect createEffect(@Nullable ILocatable origin) {
                return effectProvider.apply(origin);
            }
        };
    }

    private static <T extends ConstellationEffectProvider> T register(T effectProvider) {
        activeHelper.register(effectProvider.getRegistryName(), effectProvider);
        return effectProvider;
    }
}
