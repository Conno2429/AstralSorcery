/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: DamageSourceUtil
 * Created by HellFirePvP
 * Date: 17.11.2018 / 08:29
 *
 * PORT (1.20.1): the whole 1.16 DamageSource model this class wrapped — String damage-type keys,
 * EntityDamageSource / IndirectEntityDamageSource subclasses, and the mutating
 * setFireDamage/setDamageBypassesArmor/... setters — was replaced by data-driven, registry-backed
 * DamageType holders built through Level#damageSources(). Re-attribution and attribute mutation of an
 * existing DamageSource is no longer possible without a Level + registered DamageTypes.
 *
 * Until the DamageType subsystem lands, these helpers are reduced to compile-only stubs: the
 * DamageSource overloads pass the source through unchanged (no re-attribution), and the String-keyed /
 * mutating variants throw. Restore the full behaviour with the DamageType registration arm.
 */
public class DamageSourceUtil {

    private static final String PORT_MSG = "PORT: AstralSorcery custom DamageType subsystem not yet ported to 1.20.1";

    public static DamageSource newType(@Nonnull String damageType) {
        throw new UnsupportedOperationException(PORT_MSG);
    }

    public static DamageSource withEntityDirect(@Nonnull String damageType, @Nullable Entity source) {
        throw new UnsupportedOperationException(PORT_MSG);
    }

    public static DamageSource withEntityIndirect(@Nonnull String damageType, @Nullable Entity actualSource, @Nullable Entity indirectSource) {
        throw new UnsupportedOperationException(PORT_MSG);
    }

    @Nullable
    public static DamageSource withEntityDirect(@Nonnull DamageSource damageType, @Nullable Entity source) {
        // PORT: re-attribution requires rebuilding via Level#damageSources(); pass through for now.
        return damageType;
    }

    @Nullable
    public static DamageSource withEntityIndirect(@Nonnull DamageSource damageType, @Nullable Entity actualSource, @Nullable Entity indirectSource) {
        return damageType;
    }

    @Nullable
    public static DamageSource setToFireDamage(@Nonnull DamageSource src) {
        return src;
    }

    @Nullable
    public static DamageSource setToBypassArmor(@Nonnull DamageSource src) {
        return src;
    }

    @Nullable
    public static DamageSource changeAttribute(@Nonnull DamageSource src, Consumer<DamageSource> update) {
        return src;
    }

}
