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
 * Class: PropertiesMarble
 * Created by HellFirePvP
 * Date: 10.07.2019 / 21:02
 */
public class PropertiesMarble {

    // 1.20.1: net.minecraft.block.material.Material is removed. MaterialsAS.MARBLE
    // (MaterialBuilderAS color WHITE_TERRACOTTA, solid stone-like, no special flags)
    // unfolds into Block.Properties.of() with .mapColor(...); harvestTool(PICKAXE)/harvestLevel
    // moved to datapack mineable tags; setRequiresTool() -> requiresCorrectToolForDrops().
    public static Block.Properties defaultMarble() {
        return Block.Properties.of()
                .mapColor(MapColor.TERRACOTTA_WHITE)
                .strength(3F, 5F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE);
    }

    public static Block.Properties defaultBlackMarble() {
        // Faithful to the 1.16 source: defaultBlackMarble used create(MaterialsAS.MARBLE)
        // (the white-terracotta material), not BLACK_MARBLE.
        return Block.Properties.of()
                .mapColor(MapColor.TERRACOTTA_WHITE)
                .strength(3F, 5F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE);
    }

}
