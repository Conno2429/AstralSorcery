/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.lib.StructuresAS;
import hellfirepvp.astralsorcery.common.structure.types.StructureType;
import hellfirepvp.observerlib.api.util.BlockArray;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import java.util.function.Supplier;

import static hellfirepvp.astralsorcery.common.lib.StructureTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryStructureTypes
 * Created by HellFirePvP
 * Date: 30.05.2019 / 15:12
 */
public class RegistryStructureTypes {

    private RegistryStructureTypes() {}

    // PORT (1.20.1): the RegistryPrimer flow is removed; the custom forge registry
    // (RegistriesAS.REGISTRY_STRUCTURE_TYPES, created in RegistryRegistries#buildRegistries) is now
    // populated through RegisterEvent on the mod bus. The imperative init() body is kept intact;
    // register(..) routes each StructureType through the active RegisterHelper instead of the primer.
    private static RegisterEvent.RegisterHelper<StructureType> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryStructureTypes::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<StructureType>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_STRUCTURE_TYPES);
        event.register(key, helper -> {
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        EMPTY = registerAS("empty", () -> StructuresAS.EMPTY);

        PTYPE_ALTAR_ATTUNEMENT = registerAS("pattern_altar_attunement", () -> StructuresAS.STRUCT_ALTAR_ATTUNEMENT);
        PTYPE_ALTAR_CONSTELLATION = registerAS("pattern_altar_constellation", () -> StructuresAS.STRUCT_ALTAR_CONSTELLATION);
        PTYPE_ALTAR_TRAIT = registerAS("pattern_altar_trait", () -> StructuresAS.STRUCT_ALTAR_TRAIT);
        PTYPE_RITUAL_PEDESTAL = registerAS("pattern_ritual_pedestal", () -> StructuresAS.STRUCT_RITUAL_PEDESTAL);
        PTYPE_INFUSER = registerAS("pattern_infuser", () -> StructuresAS.STRUCT_INFUSER);
        PTYPE_ENHANCED_COLLECTOR_CRYSTAL = registerAS("pattern_enhanced_collector_crystal", () -> StructuresAS.STRUCT_ENHANCED_COLLECTOR_CRYSTAL);
        PTYPE_SPECTRAL_RELAY = registerAS("pattern_spectral_relay", () -> StructuresAS.STRUCT_SPECTRAL_RELAY);
        PTYPE_ATTUNEMENT_ALTAR = registerAS("pattern_attunement_altar", () -> StructuresAS.STRUCT_ATTUNEMENT_ALTAR);
        PTYPE_CELESTIAL_GATEWAY = registerAS("pattern_celestial_gateway", () -> StructuresAS.STRUCT_CELESTIAL_GATEWAY);
        PTYPE_SINGULARITY = registerAS("pattern_singularity", () -> StructuresAS.STRUCT_SINGULARITY);
        PTYPE_FOUNTAIN = registerAS("pattern_fountain", () -> StructuresAS.STRUCT_FOUNTAIN);
    }

    private static StructureType registerAS(String name, Supplier<BlockArray> structureSupplier) {
        return register(AstralSorcery.key(name), structureSupplier);
    }

    private static StructureType register(ResourceLocation name, Supplier<BlockArray> structureSupplier) {
        StructureType type = new StructureType(name, structureSupplier);
        activeHelper.register(type.getRegistryName(), type);
        return type;
    }

}
