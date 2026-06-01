/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.util.data.ASDataSerializers;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import static hellfirepvp.astralsorcery.common.lib.DataSerializersAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryDataSerializers
 * Created by HellFirePvP
 * Date: 06.07.2019 / 19:13
 */
public class RegistryDataSerializers {

    private RegistryDataSerializers() {}

    // PORT (1.20.1): the old DataSerializerEntry wrapper + setRegistryName + RegistryPrimer
    // flow is removed. EntityDataSerializers register directly through a DeferredRegister on
    // ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS. The serializer instances live statically
    // on ASDataSerializers, so the DataSerializersAS holder fields are assigned eagerly; the
    // DeferredRegister only carries the game-registry registration.
    private static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, AstralSorcery.MODID);

    public static void register(IEventBus modEventBus) {
        LONG = register("long", ASDataSerializers.LONG);
        VECTOR = register("vector", ASDataSerializers.VECTOR);
        FLUID = register("fluid", ASDataSerializers.FLUID);

        SERIALIZERS.register(modEventBus);
    }

    private static <V> EntityDataSerializer<V> register(String name, EntityDataSerializer<V> serializer) {
        SERIALIZERS.register(name, () -> serializer);
        return serializer;
    }

}
