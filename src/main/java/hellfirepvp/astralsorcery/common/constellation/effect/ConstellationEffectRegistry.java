/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.constellation.effect;

import hellfirepvp.astralsorcery.common.constellation.IWeakConstellation;
import hellfirepvp.astralsorcery.common.constellation.effect.aoe.*;
import hellfirepvp.astralsorcery.common.data.config.ServerConfig;
import hellfirepvp.astralsorcery.common.util.block.ILocatable;

import javax.annotation.Nullable;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ConstellationEffectRegistry
 * Created by HellFirePvP
 * Date: 11.06.2019 / 19:32
 */
public class ConstellationEffectRegistry {

    public static final String ENTITY_TAG_LUCERNA_SKIP_ENTITY = "skip.spawn.deny";

    public static void addConfigEntries(ServerConfig config) {
        config.addConfigEntry(CEffectAevitas.CONFIG);
        // PORT (1.20.1): the other constellation-effect impls (Armara/Bootes/Discidia/Evorsio/Fornax/
        // Horologium/Lucerna/Mineralis/Octans/Pelotrio/Vicio) are not yet in the build cut; re-add their
        // CONFIG entries as each effect class lands.
        //config.addConfigEntry(CEffectArmara.CONFIG);
        //config.addConfigEntry(CEffectBootes.CONFIG);
        //config.addConfigEntry(CEffectDiscidia.CONFIG);
        //config.addConfigEntry(CEffectEvorsio.CONFIG);
        //config.addConfigEntry(CEffectFornax.CONFIG);
        //config.addConfigEntry(CEffectHorologium.CONFIG);
        //config.addConfigEntry(CEffectLucerna.CONFIG);
        //config.addConfigEntry(CEffectMineralis.CONFIG);
        //config.addConfigEntry(CEffectOctans.CONFIG);
        //config.addConfigEntry(CEffectPelotrio.CONFIG);
        //config.addConfigEntry(CEffectVicio.CONFIG);
    }

    @Nullable
    public static ConstellationEffect createInstance(@Nullable ILocatable origin, IWeakConstellation constellation) {
        // PORT (1.20.1): IWeakConstellation#getConstellationEffect() is reduction-cut (the per-constellation
        // effect providers are not yet in the build); restore the lookup with that subsystem.
        return null;
    }
}
