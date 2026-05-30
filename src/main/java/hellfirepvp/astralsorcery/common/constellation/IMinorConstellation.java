/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.constellation;

// PORT (1.20.1, reduced big-bang): getShowupMoonPhases() is cut — base.MoonPhase pulls the
// unported client texture cluster (AbstractRenderableTexture/AssetLibrary/AssetLoader). Restore it
// when MoonPhase lands.
//import hellfirepvp.astralsorcery.common.base.MoonPhase;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffectProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IMinorConstellation
 * Created by HellFirePvP
 * Date: 16.11.2016 / 23:09
 */
public interface IMinorConstellation extends IConstellation {

    //public List<MoonPhase> getShowupMoonPhases(long rSeed);

    default public MutableComponent getInfoTraitEffect() {
        return Component.translatable(this.getTranslationKey() + ".trait");
    }

    default public void affectConstellationEffect(ConstellationEffectProperties properties) {}
}
