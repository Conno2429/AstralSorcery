/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration.crt;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import com.blamejared.crafttweaker.api.action.recipe.ActionRemoveRecipe;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.natives.fluid.ExpandFluid;
import hellfirepvp.astralsorcery.common.crafting.recipe.WellLiquefaction;
import hellfirepvp.astralsorcery.common.lib.RecipeTypesAS;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import org.openzen.zencode.java.ZenCodeType;

import java.awt.Color;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: WellManager
 * Created by Jaredlll08
 * Date: 03.17.2021 / 15:36
 */
@ZenRegister
@ZenCodeType.Name("mods.astralsorcery.WellManager")
public class WellManager implements IRecipeManager<WellLiquefaction> {

    @ZenCodeType.Method
    public void addRecipe(String name, Fluid output, IIngredient input, float productionMultiplier, float shatterMultiplier, @ZenCodeType.OptionalInt(0x00FF55FF) int color) {
        name = fixRecipeName(name);
        ResourceLocation recipeId = new ResourceLocation(name);
        WellLiquefaction recipe = new WellLiquefaction(recipeId, input.asVanillaIngredient(), output, new Color(color, true), productionMultiplier, shatterMultiplier);
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, recipe));
    }

    @ZenCodeType.Method
    public void removeRecipe(Fluid output) {
        CraftTweakerAPI.apply(new ActionRemoveRecipe<>(this, recipe -> output == recipe.getFluidOutput(),
                action -> "Removing Well Liquefaction recipes that output " + ExpandFluid.getCommandString(output)));
    }

    @Override
    public RecipeType<WellLiquefaction> getRecipeType() {
        return RecipeTypesAS.TYPE_WELL.getType();
    }

}
