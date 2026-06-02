/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.crystal.calc.PropertyUsage;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.CrystalPropertiesAS.Usages.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryCrystalPropertyUsages
 * Created by HellFirePvP
 * Date: 20.08.2019 / 21:51
 */
public class RegistryCrystalPropertyUsages {

    private RegistryCrystalPropertyUsages() {}

    // PORT (1.20.1): RegistryPrimer flow removed; the custom registry
    // (RegistriesAS.REGISTRY_CRYSTAL_USAGES, built in RegistryRegistries#buildRegistries) is now
    // populated through RegisterEvent on the mod bus. init() body kept; registerUsage routes
    // through the active RegisterHelper.
    private static RegisterEvent.RegisterHelper<PropertyUsage> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryCrystalPropertyUsages::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<PropertyUsage>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_CRYSTAL_USAGES);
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
        USE_RITUAL_EFFECT = createUsage("ritual.effect");
        USE_RITUAL_RANGE = createUsage("ritual.range");
        USE_COLLECTOR_CRYSTAL = createUsage("collector");
        USE_LENS_TRANSFER = createUsage("lens.transfer");
        USE_LENS_EFFECT = createUsage("lens.effect");
        USE_TOOL_DURABILITY = createUsage("tool.durability");
        USE_TOOL_EFFECTIVENESS = createUsage("tool.effectiveness");
    }

    private static <T extends PropertyUsage> T createUsage(String plainName) {
        return (T) registerUsage(new PropertyUsage(AstralSorcery.key(plainName)));
    }

    private static <T extends PropertyUsage> T registerUsage(T usage) {
        activeHelper.register(usage.getRegistryName(), usage);
        return usage;
    }

}
