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
 * Drop-in replacement for the removed {@code net.minecraftforge.registries.ForgeRegistryEntry}.
 * Stores the entry's {@link ResourceLocation} name on the object (field-on-object), restoring the
 * {@code getRegistryName()}/{@code setRegistryName()} contract AstralSorcery's element types rely on.
 * See {@link IForgeRegistryEntry} for context on why this exists.
 *
 * This class is part of the Astral Sorcery Mod
 */
public abstract class ForgeRegistryEntry<V> implements IForgeRegistryEntry<V> {

    private ResourceLocation registryName = null;

    @SuppressWarnings("unchecked")
    @Override
    public final V setRegistryName(ResourceLocation name) {
        this.registryName = name;
        return (V) this;
    }

    @Nullable
    @Override
    public final ResourceLocation getRegistryName() {
        return this.registryName;
    }
}
