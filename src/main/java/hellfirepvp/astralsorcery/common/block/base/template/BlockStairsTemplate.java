/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.block.base.template;

import hellfirepvp.astralsorcery.common.block.base.CustomItemBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BlockStairsTemplate
 * Created by HellFirePvP
 * Date: 21.07.2019 / 10:34
 */
public class BlockStairsTemplate extends StairBlock implements CustomItemBlock {

    private final BlockState baseState;

    public BlockStairsTemplate(BlockState baseState, Properties properties) {
        super(baseState, properties);
        this.baseState = baseState;
    }

    // PORT: getHarvestTool/getHarvestLevel removed in 1.20.1 (harvest is now tag-driven
    // via mineable/needs_*_tool block tags on the base state) — overrides dropped.
}
