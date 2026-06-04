/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery;

import hellfirepvp.astralsorcery.common.CommonProxy;
import hellfirepvp.astralsorcery.common.registry.RegistryArgumentTypes;
import hellfirepvp.astralsorcery.common.registry.RegistryLoot;
import hellfirepvp.astralsorcery.common.registry.RegistryContainerTypes;
import hellfirepvp.astralsorcery.common.registry.RegistryRecipeSerializers;
import hellfirepvp.astralsorcery.common.registry.RegistryRecipeTypes;
import hellfirepvp.astralsorcery.common.registry.RegistryMantleEffects;
import hellfirepvp.astralsorcery.common.registry.RegistryConstellationEffects;
import hellfirepvp.astralsorcery.common.registry.RegistryEntities;
import hellfirepvp.astralsorcery.common.registry.RegistryDataSerializers;
import hellfirepvp.astralsorcery.common.registry.RegistryEnchantments;
import hellfirepvp.astralsorcery.common.registry.RegistryBlocks;
import hellfirepvp.astralsorcery.common.registry.RegistryFluids;
import hellfirepvp.astralsorcery.common.registry.RegistryItems;
import hellfirepvp.astralsorcery.common.registry.RegistryPerkAttributeReaders;
import hellfirepvp.astralsorcery.common.registry.RegistryTileEntities;
import hellfirepvp.astralsorcery.common.registry.RegistryPerkAttributeTypes;
import hellfirepvp.astralsorcery.common.registry.RegistryPerkConverters;
import hellfirepvp.astralsorcery.common.registry.RegistryPerkCustomModifiers;
import hellfirepvp.astralsorcery.common.registry.RegistryRegistries;
import hellfirepvp.astralsorcery.common.registry.RegistrySounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.data.loading.DatagenModLoader;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AstralSorcery
 * Created by HellFirePvP
 * Date: 19.04.2019 / 18:14
 */
@Mod(AstralSorcery.MODID)
public class AstralSorcery {

    public static final String MODID = "astralsorcery";
    public static final String NAME = "Astral Sorcery";

    public static Logger log = LogManager.getLogger(NAME);

    private static AstralSorcery instance;
    private static ModContainer modContainer;

    // PORT (1.20.1): CommonProxy now compiles (session #49), so getProxy() is restored to unblock the
    // large downstream that calls AstralSorcery.getProxy(). Server-side CommonProxy is instantiated
    // directly; the ClientProxy DistExecutor split is restored once ClientProxy (render) ports. The
    // lifecycle calls (proxy.initialize()/attachEventHandlers) stay disabled until CommonProxy's stubbed
    // subsystem wiring is filled in — the minimal mod-bus registration bootstrap below covers what is
    // already ported, and enabling attachLifecycle here would double-register buildRegistries.
    private final CommonProxy proxy;

    public AstralSorcery() {
        instance = this;
        modContainer = ModList.get().getModContainerById(MODID).get();

        // PORT (Phase 2, 1.20.1): minimal mod-bus registration bootstrap. The full proxy
        // wiring (DistExecutor ClientProxy/CommonProxy + attachLifecycle/attachEventHandlers)
        // stays disabled below until the CommonProxy monolith ports; this hook brings up the
        // already-ported, DeferredRegister-based content directly on the mod event bus,
        // independent of CommonProxy. Add further RegistryX.register(modEventBus) calls here
        // as each registry migrates off the removed RegistryPrimer/setRegistryName flow.
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(RegistryRegistries::buildRegistries);
        RegistryDataSerializers.register(modEventBus);
        RegistryEnchantments.register(modEventBus);
        RegistrySounds.register(modEventBus);
        RegistryBlocks.register(modEventBus);
        RegistryItems.register(modEventBus);
        RegistryFluids.register(modEventBus);
        RegistryTileEntities.register(modEventBus);
        RegistryPerkAttributeTypes.register(modEventBus);
        RegistryPerkConverters.register(modEventBus);
        RegistryPerkCustomModifiers.register(modEventBus);
        RegistryPerkAttributeReaders.register(modEventBus);
        RegistryArgumentTypes.register(modEventBus);
        RegistryContainerTypes.register(modEventBus);
        RegistryRecipeSerializers.register(modEventBus);
        RegistryRecipeTypes.register(modEventBus);
        RegistryMantleEffects.register(modEventBus);
        RegistryConstellationEffects.register(modEventBus);
        RegistryEntities.register(modEventBus);
        modEventBus.addListener(RegistryEntities::initAttributes);
        RegistryLoot.register(modEventBus);

        // PORT (1.20.1): restore the DistExecutor ClientProxy/CommonProxy split + lifecycle wiring once
        // ClientProxy ports and CommonProxy's stubbed subsystems land.
        // this.proxy = DistExecutor.unsafeRunForDist(() -> ClientProxy::new, () -> CommonProxy::new);
        this.proxy = new CommonProxy();
        // this.proxy.initialize();
        // this.proxy.attachEventHandlers(MinecraftForge.EVENT_BUS);
    }

    public static AstralSorcery getInstance() {
        return instance;
    }

    public static ModContainer getModContainer() {
        return modContainer;
    }

    public static CommonProxy getProxy() {
        return getInstance().proxy;
    }

    public static ResourceLocation key(String path) {
        return new ResourceLocation(AstralSorcery.MODID, path);
    }

    public static boolean isDoingDataGeneration() {
        return DatagenModLoader.isRunningDataGen();
    }
}
