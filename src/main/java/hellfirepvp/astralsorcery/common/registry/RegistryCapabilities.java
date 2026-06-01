/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.capability.ChunkFluidEntry;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static hellfirepvp.astralsorcery.common.lib.CapabilitiesAS.CHUNK_FLUID;
import static hellfirepvp.astralsorcery.common.lib.CapabilitiesAS.CHUNK_FLUID_KEY;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryCapabilities
 * Created by HellFirePvP
 * Date: 19.07.2019 / 13:59
 */
public class RegistryCapabilities {

    private RegistryCapabilities() {}

    public static void init(IEventBus modEventBus) {
        // PORT (1.20.1): the 1.16 CapabilityManager.register(class, IStorage, factory) + Capability.IStorage
        // were removed in 1.17. Registration is now a mod-bus RegisterCapabilitiesEvent (just the class;
        // INBTSerializable handles persistence). Attaching stays a forge-bus generic AttachCapabilitiesEvent.
        modEventBus.addListener(RegistryCapabilities::registerCapabilities);

        MinecraftForge.EVENT_BUS.addGenericListener(LevelChunk.class, RegistryCapabilities::attachChunkCapability);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ChunkFluidEntry.class);
    }

    private static void attachChunkCapability(AttachCapabilitiesEvent<LevelChunk> chunkEvent) {
        chunkEvent.addCapability(CHUNK_FLUID_KEY, serializeableProvider(new ChunkFluidEntry()));
    }

    private static ICapabilitySerializable<CompoundTag> serializeableProvider(ChunkFluidEntry defaultInstance) {
        return new ICapabilitySerializable<CompoundTag>() {
            private final LazyOptional<ChunkFluidEntry> instance = LazyOptional.of(() -> defaultInstance);

            @Nonnull
            @Override
            public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
                return CHUNK_FLUID.orEmpty(cap, this.instance);
            }

            @Override
            public CompoundTag serializeNBT() {
                return defaultInstance.serializeNBT();
            }

            @Override
            public void deserializeNBT(CompoundTag nbt) {
                defaultInstance.deserializeNBT(nbt);
            }
        };
    }

}
