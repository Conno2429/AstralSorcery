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
import net.minecraft.world.level.material.MapColor;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: PropertiesWood
 * Created by HellFirePvP
 * Date: 20.07.2019 / 20:00
 */
public class PropertiesWood {

    // 1.20.1: MaterialsAS.INFUSED_WOOD (MaterialBuilderAS color BROWN + flammable()) unfolds into
    // Block.Properties.of().mapColor(...). The "flammable" Material flag governed fire spread, which
    // in 1.17+ is driven by the Forge getFlammability()/getFireSpreadSpeed() block hooks instead --
    // BlockInfusedWoodTemplate already overrides getFlammability() = 60, so burn behavior is preserved.
    // harvestTool(AXE) moved to datapack mineable tags.
    public static Block.Properties defaultInfusedWood() {
        return Block.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .strength(2.5F, 7F)
                .sound(SoundType.WOOD);
    }

}
