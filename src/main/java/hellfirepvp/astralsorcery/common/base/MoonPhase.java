/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.base;

// PORT (1.20.1, reduced): getTexture() is cut — it pulls the unported client texture cluster
// (AbstractRenderableTexture/AssetLibrary/AssetLoader; AssetLoader still 1.16.5). Its only consumers
// (client/screen ScreenConstellationPaper + ScreenJournalConstellationDetail) are OUT of build.
// Restore the method + these imports when that asset cluster lands.
//import hellfirepvp.astralsorcery.client.resource.AbstractRenderableTexture;
//import hellfirepvp.astralsorcery.client.resource.AssetLibrary;
//import hellfirepvp.astralsorcery.client.resource.AssetLoader;
import hellfirepvp.astralsorcery.common.util.MiscUtils;
import net.minecraft.world.level.LevelAccessor;

/**
* This class is part of the Astral Sorcery Mod
* The complete source code for this mod can be found on github.
* Class: MoonPhase
* Created by HellFirePvP
* Date: 17.11.2016 / 02:45
*/
public enum MoonPhase {

    FULL, WANING_3_4, WANING_1_2, WANING_1_4,
    NEW, WAXING_1_4, WAXING_1_2, WAXING_3_4;

    public static MoonPhase fromWorld(LevelAccessor world) {
        return MiscUtils.getEnumEntry(MoonPhase.class, world.dimensionType().moonPhase(world.dayTime()));
    }

    // PORT (1.20.1, reduced): client-only getTexture() cut — see header note.
    //@OnlyIn(Dist.CLIENT)
    //public AbstractRenderableTexture getTexture() {
    //    return AssetLibrary.loadTexture(AssetLoader.TextureLocation.MISC, "moon_" + this.name().toLowerCase(Locale.ROOT));
    //}

}
