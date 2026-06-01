/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.crafting.nojson.freezing;

import hellfirepvp.astralsorcery.AstralSorcery;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fluids.FluidType;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: FluidFreezingRecipe
 * Created by HellFirePvP
 * Date: 30.11.2019 / 21:09
 */
public class FluidFreezingRecipe extends BlockFreezingRecipe {

    public FluidFreezingRecipe() {
        super(AstralSorcery.key("all_fluids_freezing"),
                (world, pos, state) -> state.getFluidState().isSource() &&
                        state.getFluidState().createLegacyBlock().equals(state),
                (worldPos, state) -> {
                    FluidType fType = state.getFluidState().getType().getFluidType();
                    int temperature = fType.getTemperature(state.getFluidState(), worldPos.getWorld(), worldPos);
                    if (temperature <= 300) {
                        return Blocks.ICE.defaultBlockState();
                    } else if (temperature >= 500) {
                        return Blocks.OBSIDIAN.defaultBlockState();
                    }
                    return state;
                });
    }
}
