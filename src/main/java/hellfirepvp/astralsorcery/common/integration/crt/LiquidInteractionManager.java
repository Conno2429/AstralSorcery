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
import com.blamejared.crafttweaker.api.fluid.IFluidStack;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.item.MCItemStackMutable;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import hellfirepvp.astralsorcery.common.crafting.recipe.LiquidInteraction;
import hellfirepvp.astralsorcery.common.crafting.recipe.interaction.InteractionResult;
import hellfirepvp.astralsorcery.common.crafting.recipe.interaction.ResultDropItem;
import hellfirepvp.astralsorcery.common.crafting.recipe.interaction.ResultSpawnEntity;
import hellfirepvp.astralsorcery.common.lib.RecipeTypesAS;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeType;
import org.openzen.zencode.java.ZenCodeType;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: LiquidInteractionManager
 * Created by Jaredlll08
 * Date: 03.17.2021 / 15:36
 */
@ZenRegister
@ZenCodeType.Name("mods.astralsorcery.LiquidInteractionManager")
public class LiquidInteractionManager implements IRecipeManager<LiquidInteraction> {

    @ZenCodeType.Method
    public void addRecipe(String name, IItemStack output, IFluidStack reactant1, float chanceConsumeReactant1, IFluidStack reactant2, float chanceConsumeReactant2, int weight) {
        name = fixRecipeName(name);
        ResourceLocation recipeId = new ResourceLocation(name);
        LiquidInteraction recipe = new LiquidInteraction(recipeId, reactant1.getInternal(), chanceConsumeReactant1, reactant2.getInternal(), chanceConsumeReactant2, weight, ResultDropItem.dropItem(output.getInternal()));
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, recipe, "Drop Item"));
    }

    @ZenCodeType.Method
    public void addRecipe(String name, EntityType<?> output, IFluidStack reactant1, float chanceConsumeReactant1, IFluidStack reactant2, float chanceConsumeReactant2, int weight) {
        name = fixRecipeName(name);
        ResourceLocation recipeId = new ResourceLocation(name);
        LiquidInteraction recipe = new LiquidInteraction(recipeId, reactant1.getInternal(), chanceConsumeReactant1, reactant2.getInternal(), chanceConsumeReactant2, weight, ResultSpawnEntity.spawnEntity(output));
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, recipe, "Spawn Entity"));
    }

    @ZenCodeType.Method
    public void removeRecipe(IItemStack output) {
        CraftTweakerAPI.apply(new ActionRemoveRecipe<>(this, recipe -> {
            InteractionResult result = recipe.getResult();
            if (result instanceof ResultDropItem) {
                return output.matches(new MCItemStackMutable(((ResultDropItem) result).getOutput()), false);
            }
            return false;
        }).describeDefaultRemoval(output));
    }

    @ZenCodeType.Method
    public void removeRecipe(EntityType<?> entityType) {
        CraftTweakerAPI.apply(new ActionRemoveRecipe<>(this, recipe -> {
            InteractionResult result = recipe.getResult();
            if (result instanceof ResultSpawnEntity) {
                return entityType == ((ResultSpawnEntity) result).getEntityType();
            }
            return false;
        }));
    }

    @Override
    public RecipeType<LiquidInteraction> getRecipeType() {
        return RecipeTypesAS.TYPE_LIQUID_INTERACTION.getType();
    }
}
