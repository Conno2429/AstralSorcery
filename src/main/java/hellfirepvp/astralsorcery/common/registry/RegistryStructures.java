/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.structure.*;
import hellfirepvp.observerlib.api.ObserverProvider;
import hellfirepvp.observerlib.api.structure.MatchableStructure;
import hellfirepvp.observerlib.api.util.PatternBlockArray;
import hellfirepvp.observerlib.common.change.ObserverProviderStructure;
import hellfirepvp.observerlib.common.registry.RegistryProviders;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

import static hellfirepvp.astralsorcery.common.lib.StructuresAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryStructures
 * Created by HellFirePvP
 * Date: 09.07.2019 / 19:36
 *
 * PORT (1.20.1): the RegistryPrimer flow is removed. AS multiblock patterns (MatchableStructure) and their
 * change-observer providers (ObserverProviderStructure) now register into ObserverLib's two forge registries
 * (observerlib:matchable_structures and observerlib:observer_providers) via RegisterEvent on the mod bus.
 * init() (idempotent) builds the StructuresAS.STRUCT_* patterns and collects them + their providers; binding
 * is deferred to onRegister since a RegisterHelper is only valid during its own event. Without this,
 * StructureType#observe -> ObserverProviderStructure#provideObserver throws "unknown structure" (e.g. a
 * ticking TileAltar checking its multiblock).
 */
public class RegistryStructures {

    private RegistryStructures() {}

    private static boolean built = false;
    private static final List<MatchableStructure> pendingStructures = new ArrayList<>();
    private static final List<ObserverProvider> pendingProviders = new ArrayList<>();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryStructures::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<MatchableStructure>> structKey =
                ResourceKey.createRegistryKey(hellfirepvp.observerlib.common.registry.RegistryStructures.REGISTRY_NAME);
        event.register(structKey, helper -> {
            init();
            for (MatchableStructure struct : pendingStructures) {
                helper.register(struct.getRegistryName(), struct);
            }
        });

        ResourceKey<Registry<ObserverProvider>> providerKey =
                ResourceKey.createRegistryKey(RegistryProviders.REGISTRY_NAME);
        event.register(providerKey, helper -> {
            init();
            for (ObserverProvider provider : pendingProviders) {
                helper.register(provider.getRegistryName(), provider);
            }
        });
    }

    public static void init() {
        if (built) {
            return;
        }

        EMPTY = register(new PatternBlockArray(AstralSorcery.key("empty")));

        STRUCT_ALTAR_ATTUNEMENT = register(new PatternAltarAttunement());
        STRUCT_ALTAR_CONSTELLATION = register(new PatternAltarConstellation());
        STRUCT_ALTAR_TRAIT = register(new PatternAltarTrait());
        STRUCT_RITUAL_PEDESTAL = register(new PatternRitualPedestal());
        STRUCT_INFUSER = register(new PatternInfuser());
        STRUCT_ENHANCED_COLLECTOR_CRYSTAL = register(new PatternEnhancedCollectorCrystal());
        STRUCT_SPECTRAL_RELAY = register(new PatternSpectralRelay());
        STRUCT_ATTUNEMENT_ALTAR = register(new PatternAttunementAltar());
        STRUCT_CELESTIAL_GATEWAY = register(new PatternCelestialGateway());
        STRUCT_SINGULARITY = register(new PatternSingularity());
        STRUCT_FOUNTAIN = register(new PatternFountain());

        built = true;
    }

    private static <T extends MatchableStructure> T register(T struct) {
        pendingStructures.add(struct);
        pendingProviders.add(new ObserverProviderStructure(struct.getRegistryName()));
        return struct;
    }

}
