/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.data.loading.DatagenModLoader;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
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

    // PORT (Phase 2, 1.20.1): proxy wiring is temporarily disabled so the static
    // surface (MODID/key/log) compiles standalone and unblocks the ~hundreds of
    // classes that only need AstralSorcery.key(). CommonProxy is the dependency
    // monolith (imports nearly every subsystem); the proxy field, getProxy(), and
    // the constructor wiring below are restored once CommonProxy/ClientProxy port.
    // private final CommonProxy proxy;

    public AstralSorcery() {
        instance = this;
        modContainer = ModList.get().getModContainerById(MODID).get();

        // this.proxy = DistExecutor.unsafeRunForDist(() -> ClientProxy::new, () -> CommonProxy::new);
        // this.proxy.initialize();
        // this.proxy.attachLifecycle(FMLJavaModLoadingContext.get().getModEventBus());
        // this.proxy.attachEventHandlers(MinecraftForge.EVENT_BUS);
    }

    public static AstralSorcery getInstance() {
        return instance;
    }

    public static ModContainer getModContainer() {
        return modContainer;
    }

    // PORT (Phase 2, 1.20.1): restore once CommonProxy is ported.
    // public static CommonProxy getProxy() {
    //     return getInstance().proxy;
    // }

    public static ResourceLocation key(String path) {
        return new ResourceLocation(AstralSorcery.MODID, path);
    }

    public static boolean isDoingDataGeneration() {
        return DatagenModLoader.isRunningDataGen();
    }
}
