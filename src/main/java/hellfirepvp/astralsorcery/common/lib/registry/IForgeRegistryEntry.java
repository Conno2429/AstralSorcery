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
 * NOTE: the old {@code getRegistryType()} method is intentionally NOT reproduced yet — its only
 * consumers (the InternalRegistryPrimer mechanism and IConstellation) are not ported. Add it here
 * when that registry machinery is ported, with its real requirements visible.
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
}
