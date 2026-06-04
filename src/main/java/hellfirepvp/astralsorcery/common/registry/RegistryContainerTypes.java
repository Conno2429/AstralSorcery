/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.client.screen.ScreenObservatory;
import hellfirepvp.astralsorcery.client.screen.container.*;
import hellfirepvp.astralsorcery.common.container.ContainerObservatory;
import hellfirepvp.astralsorcery.common.container.factory.*;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.ContainerTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryContainerTypes
 * Created by HellFirePvP
 * Date: 09.08.2019 / 21:15
 */
public class RegistryContainerTypes {

    private RegistryContainerTypes() {}

    // PORT (1.20.1): ScreenManager -> MenuScreens; ContainerType -> MenuType; the legacy
    // new ContainerType<>(factory) + setRegistryName + RegistryPrimer flow is replaced by
    // IForgeMenuType.create(factory) registered via RegisterEvent on the MENU_TYPES registry.
    private static RegisterEvent.RegisterHelper<MenuType<?>> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryContainerTypes::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.MENU_TYPES, helper -> {
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        TOME = register("tome", new ContainerTomeProvider.Factory());
        OBSERVATORY = register("observatory", new ContainerObservatoryProvider.Factory());

        ALTAR_DISCOVERY = register("altar_discovery", new ContainerAltarDiscoveryProvider.Factory());
        ALTAR_ATTUNEMENT = register("altar_attunement", new ContainerAltarAttunementProvider.Factory());
        ALTAR_CONSTELLATION = register("altar_constellation", new ContainerAltarConstellationProvider.Factory());
        ALTAR_RADIANCE = register("altar_radiance", new ContainerAltarRadianceProvider.Factory());
    }

    @OnlyIn(Dist.CLIENT)
    public static void initClient() {
        MenuScreens.register(TOME, ScreenContainerTome::new);
        MenuScreens.register(OBSERVATORY,
                (MenuScreens.ScreenConstructor<ContainerObservatory, ScreenObservatory>)
                        (observatory, playerInventory, name) -> new ScreenObservatory(observatory));
        MenuScreens.register(ALTAR_DISCOVERY, ScreenContainerAltarDiscovery::new);
        MenuScreens.register(ALTAR_ATTUNEMENT, ScreenContainerAltarAttunement::new);
        MenuScreens.register(ALTAR_CONSTELLATION, ScreenContainerAltarConstellation::new);
        MenuScreens.register(ALTAR_RADIANCE, ScreenContainerAltarRadiance::new);
    }

    private static <C extends AbstractContainerMenu, T extends MenuType<C>> T register(String name, IContainerFactory<C> containerFactory) {
        return register(AstralSorcery.key(name), containerFactory);
    }

    @SuppressWarnings("unchecked")
    private static <C extends AbstractContainerMenu, T extends MenuType<C>> T register(ResourceLocation name, IContainerFactory<C> containerFactory) {
        MenuType<C> type = IForgeMenuType.create(containerFactory);
        activeHelper.register(name, type);
        return (T) type;
    }
}
