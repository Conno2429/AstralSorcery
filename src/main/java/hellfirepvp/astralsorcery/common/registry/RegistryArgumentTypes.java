/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.cmd.argument.ArgumentTypeConstellation;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryArgumentTypes
 * Created by HellFirePvP
 * Date: 04.12.2020 / 16:21
 */
public class RegistryArgumentTypes {

    // PORT (1.20.1): the static ArgumentTypes.register(name, class, IArgumentSerializer) flow was
    // removed; command argument types are now a vanilla registry (Registries.COMMAND_ARGUMENT_TYPE).
    // Register an ArgumentTypeInfo via DeferredRegister, mapping the class through
    // ArgumentTypeInfos.registerByClass. Singleton (context-free) types use SingletonArgumentInfo.
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPES =
            DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, AstralSorcery.MODID);

    static {
        ARGUMENT_TYPES.register("constellation", () -> ArgumentTypeInfos.registerByClass(
                ArgumentTypeConstellation.class,
                SingletonArgumentInfo.contextFree(ArgumentTypeConstellation::any)));
    }

    private RegistryArgumentTypes() {}

    public static void register(IEventBus modEventBus) {
        ARGUMENT_TYPES.register(modEventBus);
    }
}
