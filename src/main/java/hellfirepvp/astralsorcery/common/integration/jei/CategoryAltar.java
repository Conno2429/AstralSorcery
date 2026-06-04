/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration.jei;

import com.mojang.blaze3d.systems.RenderSystem;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.client.util.Blending;
import hellfirepvp.astralsorcery.client.util.RenderingConstellationUtils;
import hellfirepvp.astralsorcery.common.block.tile.BlockAltar;
import hellfirepvp.astralsorcery.common.block.tile.altar.AltarType;
import hellfirepvp.astralsorcery.common.constellation.IConstellation;
import hellfirepvp.astralsorcery.common.crafting.helper.WrappedIngredient;
import hellfirepvp.astralsorcery.common.crafting.recipe.SimpleAltarRecipe;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.AltarRecipeGrid;
import hellfirepvp.astralsorcery.common.lib.RecipeTypesAS;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.awt.Color;
import java.util.Collections;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: CategoryAltar
 * Created by HellFirePvP
 * Date: 05.09.2020 / 14:16
 */
public class CategoryAltar extends JEICategory<SimpleAltarRecipe> {

    private final IDrawable background, icon;
    private final AltarType altarType;

    public CategoryAltar(RecipeType<SimpleAltarRecipe> type, String textureRef, BlockAltar altarRef, IGuiHelper guiHelper) {
        super(type);
        this.background = guiHelper.createDrawable(AstralSorcery.key(String.format("textures/gui/jei/%s.png", textureRef)), 0, 0, 116, 162);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(altarRef));
        this.altarType = altarRef.getAltarType();
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    public AltarType getAltarType() {
        return altarType;
    }

    @Override
    public List<SimpleAltarRecipe> getRecipes() {
        return RecipeTypesAS.TYPE_ALTAR.getRecipes(recipe -> recipe.getAltarType().equals(this.getAltarType()));
    }

    @Override
    public void draw(SimpleAltarRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        if (recipe.getFocusConstellation() != null) {
            RenderSystem.enableBlend();
            Blending.DEFAULT.apply();
            IConstellation cst = recipe.getFocusConstellation();
            RenderingConstellationUtils.renderConstellationIntoGUI(Color.BLACK, cst, guiGraphics.pose(),
                    0, 0, 0,
                    50, 50, 1.2F,
                    () -> 0.9F, true, false);
            RenderSystem.disableBlend();
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SimpleAltarRecipe altarRecipe, IFocusGroup focuses) {
        AltarRecipeGrid grid = altarRecipe.getInputs();

        int step = 19;
        int xOffset = 11;
        int yOffset = 57;
        for (int yy = 0; yy < AltarRecipeGrid.GRID_SIZE; yy++) {
            for (int xx = 0; xx < AltarRecipeGrid.GRID_SIZE; xx++) {
                int slot = xx + yy * AltarRecipeGrid.GRID_SIZE;
                builder.addSlot(RecipeIngredientRole.INPUT, xOffset + step * xx + 1, yOffset + step * yy + 1)
                        .addItemStacks(ingredientStacks(grid.getIngredient(slot)));
            }
        }

        int centerX = 49;
        int centerY = 95;
        List<WrappedIngredient> relays = altarRecipe.getRelayInputs();
        int additional = relays.size();
        for (int i = 0; i < additional; i++) {
            double part = ((double) i) / ((double) additional) * 2.0 * Math.PI; //Shift by half a period
            part = Mth.clamp(part, 0, 2.0 * Math.PI);
            part += Math.PI;
            double xAdd = Math.sin(part) * 60.0;
            double yAdd = Math.cos(part) * 60.0;
            builder.addSlot(RecipeIngredientRole.INPUT, Mth.floor(centerX + xAdd) + 1, Mth.floor(centerY + yAdd) + 1)
                    .addItemStacks(ingredientStacks(relays.get(i).getIngredient()));
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 48 + 1, 18 + 1)
                .addItemStacks(Collections.singletonList(altarRecipe.getOutputForRender(Collections.emptyList())));
    }
}
