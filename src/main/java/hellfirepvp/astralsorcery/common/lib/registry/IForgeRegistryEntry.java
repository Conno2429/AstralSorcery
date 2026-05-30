/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.lib.registry;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

/**
 * Drop-in replacement for the removed {@code net.minecraftforge.registries.IForgeRegistryEntry}.
 *
 * Minecraft 1.20.1 / Forge 47 dropped self-identifying registry entries (no more
 * {@code getRegistryName()}/{@code setRegistryName()}). AstralSorcery's custom-registry element
 * types pervasively expect to know their own {@link ResourceLocation} name, so we restore that
 * behaviour by storing it on the object itself (field-on-object approach) — see {@link ForgeRegistryEntry}.
 *
 * The old {@code getRegistryType()} method is restored here as a {@code null}-returning DEFAULT
 * (not abstract): IConstellation overrides it with its real {@code IConstellation.class}, while the
 * other element types (PropertyUsage, StructureType, ...) inherit the harmless null default — their
 * only real consumer (the InternalRegistryPrimer mechanism) is not ported yet.
 *
 * This class is part of the Astral Sorcery Mod
 */
public interface IForgeRegistryEntry<V> {

    V setRegistryName(ResourceLocation name);

    @Nullable
    ResourceLocation getRegistryName();

    default V setRegistryName(String name) {
        return setRegistryName(new ResourceLocation(name));
    }

    @Nullable
    default Class<V> getRegistryType() {
        return null;
    }
}
