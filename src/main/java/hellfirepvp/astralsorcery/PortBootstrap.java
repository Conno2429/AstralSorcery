/*******************************************************************************
 * HellFirePvP / Astral Sorcery
 *
 * 1.20.1 PORT — TEMPORARY BOOTSTRAP ENTRYPOINT.
 ******************************************************************************/

package hellfirepvp.astralsorcery;

import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Phase 1 bootstrap entrypoint for the 1.20.1 port.
 *
 * <p>The full mod entrypoint lives in {@link AstralSorcery}, but it (and the
 * ~1300 source files it pulls in) does not yet compile against 1.20.1. To
 * establish a green build that validates the toolchain, dependency resolution
 * and mods.toml/mixin/AT plumbing, only this class is compiled (see the
 * {@code sourceSets.main.java.include} block in build.gradle). As packages are
 * ported they are added to that include list; this class is removed once the
 * real {@link AstralSorcery} entrypoint compiles.
 */
@Mod(PortBootstrap.MODID)
public class PortBootstrap {

    public static final String MODID = "astralsorcery";

    private static final Logger LOG = LogManager.getLogger("Astral Sorcery");

    public PortBootstrap() {
        LOG.info("Astral Sorcery 1.20.1 port bootstrap loaded — toolchain OK.");
    }
}
