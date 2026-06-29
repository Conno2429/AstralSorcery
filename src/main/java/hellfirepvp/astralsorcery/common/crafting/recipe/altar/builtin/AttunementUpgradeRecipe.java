/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.crafting.recipe.altar.builtin;

import hellfirepvp.astralsorcery.common.block.tile.altar.AltarType;
import hellfirepvp.astralsorcery.common.crafting.recipe.SimpleAltarRecipe;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.ActiveSimpleAltarRecipe;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.AltarRecipeGrid;
import hellfirepvp.astralsorcery.common.data.research.ProgressionTier;
import hellfirepvp.astralsorcery.common.data.research.ResearchManager;
import hellfirepvp.astralsorcery.common.data.research.ResearchProgression;
import hellfirepvp.astralsorcery.common.lib.AltarRecipeEffectsAS;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.tile.altar.TileAltar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.LogicalSide;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AttunementUpgradeRecipe
 * Created by HellFirePvP
 * Date: 27.09.2019 / 22:23
 */
public class AttunementUpgradeRecipe extends SimpleAltarRecipe {

    public AttunementUpgradeRecipe(ResourceLocation recipeId, AltarType altarType, int duration, int starlightRequirement, AltarRecipeGrid recipeGrid) {
        super(recipeId, altarType, duration, starlightRequirement, recipeGrid);

        this.addAltarEffect(AltarRecipeEffectsAS.UPGRADE_ALTAR);
    }

    public static AttunementUpgradeRecipe convertToThis(SimpleAltarRecipe other) {
        return new AttunementUpgradeRecipe(other.getId(), other.getAltarType(), other.getDuration(), other.getStarlightRequirement(), other.getInputs());
    }

    @Nonnull
    @Override
    public List<ItemStack> getOutputs(TileAltar altar) {
        return Collections.emptyList();
    }

    @Override
    public boolean matches(LogicalSide side, Player crafter, TileAltar altar, boolean ignoreStarlightRequirement) {
        return altar.getAltarType() == AltarType.DISCOVERY && super.matches(side, crafter, altar, ignoreStarlightRequirement);
    }

    @Override
    public void onRecipeCompletion(TileAltar altar, ActiveSimpleAltarRecipe activeRecipe) {
        super.onRecipeCompletion(altar, activeRecipe);

        // PORT (1.20.1): restored — altar blocks landed. Swap the block to the next tier in place; the
        // TileAltar BlockEntityType is valid for all altar blocks (RegistryTileEntities), so the tile +
        // inventory + starlight survive, and BlockAltar.onRemove fires updateType() to retype it.
        Level world = altar.getWorld();
        if (world == null || world.isClientSide()) {
            return;
        }
        world.setBlock(altar.getPos(), BlocksAS.ALTAR_ATTUNEMENT.defaultBlockState(), Block.UPDATE_ALL);

        Player crafter = activeRecipe.tryGetCraftingPlayerServer();
        if (crafter != null) {
            ResearchManager.grantProgress(crafter, ProgressionTier.ATTUNEMENT);
            ResearchManager.grantResearch(crafter, ResearchProgression.ATTUNEMENT);
        }
    }
}
