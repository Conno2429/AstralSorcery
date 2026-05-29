/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.block.properties;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: PropertiesGlass
 * Created by HellFirePvP
 * Date: 10.07.2019 / 21:03
 */
public class PropertiesGlass {

    public static Block.Properties coatedGlass() {
        return Block.Properties.of()
                .strength(1F, 5F)
                .sound(SoundType.GLASS);
    }

}
