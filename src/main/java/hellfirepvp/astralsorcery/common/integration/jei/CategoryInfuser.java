/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration.jei;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.crafting.recipe.LiquidInfusion;
import hellfirepvp.astralsorcery.common.integration.IntegrationJEI;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.RecipeTypesAS;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidType;

import java.util.Collections;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: CategoryInfuser
 * Created by HellFirePvP
 * Date: 05.09.2020 / 12:37
 */
public class CategoryInfuser extends JEICategory<LiquidInfusion> {

    private static final int[][] FLUID_POSITIONS = {
            {30, 57}, {49, 57}, {68, 57}, {11, 76}, {87, 76}, {11, 95},
            {87, 95}, {11, 114}, {87, 114}, {30, 133}, {49, 133}, {68, 133}
    };

    private final IDrawable background, icon;

    public CategoryInfuser(IGuiHelper guiHelper) {
        super(IntegrationJEI.CATEGORY_INFUSER);
        this.background = guiHelper.createDrawable(AstralSorcery.key("textures/gui/jei/infuser.png"), 0, 0, 116, 162);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(BlocksAS.INFUSER));
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public List<LiquidInfusion> getRecipes() {
        return RecipeTypesAS.TYPE_INFUSION.getAllRecipes();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LiquidInfusion recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 49 + 1, 95 + 1)
                .addItemStacks(ingredientStacks(recipe.getItemInput()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 48 + 1, 18 + 1)
                .addItemStacks(Collections.singletonList(recipe.getOutputForRender(Collections.emptyList())));

        for (int[] pos : FLUID_POSITIONS) {
            builder.addSlot(RecipeIngredientRole.INPUT, pos[0] + 1, pos[1] + 1)
                    .addFluidStack(recipe.getLiquidInput(), FluidType.BUCKET_VOLUME)
                    .setFluidRenderer(FluidType.BUCKET_VOLUME, false, 16, 16);
        }
    }
}
