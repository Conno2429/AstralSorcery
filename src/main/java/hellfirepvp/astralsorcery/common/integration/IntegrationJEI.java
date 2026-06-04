/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.constellation.IConstellation;
import hellfirepvp.astralsorcery.common.crafting.recipe.BlockTransmutation;
import hellfirepvp.astralsorcery.common.crafting.recipe.LiquidInfusion;
import hellfirepvp.astralsorcery.common.crafting.recipe.LiquidInteraction;
import hellfirepvp.astralsorcery.common.crafting.recipe.SimpleAltarRecipe;
import hellfirepvp.astralsorcery.common.crafting.recipe.WellLiquefaction;
import hellfirepvp.astralsorcery.common.integration.jei.*;
import hellfirepvp.astralsorcery.common.item.ItemResonator;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IntegrationJEI
 * Created by HellFirePvP
 * Date: 25.07.2020 / 09:23
 */
@JeiPlugin
public class IntegrationJEI implements IModPlugin {

    public static final List<JEICategory<?>> CATEGORIES = new ArrayList<>();

    // JEI 9+ replaced the (ResourceLocation uid + recipe Class) split with a typed RecipeType<T>.
    public static final RecipeType<SimpleAltarRecipe> CATEGORY_ALTAR_ATTUNEMENT = RecipeType.create(AstralSorcery.MODID, "altar_attunement", SimpleAltarRecipe.class);
    public static final RecipeType<SimpleAltarRecipe> CATEGORY_ALTAR_CONSTELLATION = RecipeType.create(AstralSorcery.MODID, "altar_constellation", SimpleAltarRecipe.class);
    public static final RecipeType<SimpleAltarRecipe> CATEGORY_ALTAR_DISCOVERY = RecipeType.create(AstralSorcery.MODID, "altar_discovery", SimpleAltarRecipe.class);
    public static final RecipeType<SimpleAltarRecipe> CATEGORY_ALTAR_TRAIT = RecipeType.create(AstralSorcery.MODID, "altar_trait", SimpleAltarRecipe.class);
    public static final RecipeType<LiquidInfusion> CATEGORY_INFUSER = RecipeType.create(AstralSorcery.MODID, "infuser", LiquidInfusion.class);
    public static final RecipeType<LiquidInteraction> CATEGORY_LIQUID_INTERACTION = RecipeType.create(AstralSorcery.MODID, "interaction", LiquidInteraction.class);
    public static final RecipeType<BlockTransmutation> CATEGORY_TRANSMUTATION = RecipeType.create(AstralSorcery.MODID, "transmutation", BlockTransmutation.class);
    public static final RecipeType<WellLiquefaction> CATEGORY_WELL = RecipeType.create(AstralSorcery.MODID, "well", WellLiquefaction.class);

    public static IJeiRuntime runtime = null;

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registry) {
        registry.useNbtForSubtypes(
                ItemsAS.ATTUNED_ROCK_CRYSTAL,
                ItemsAS.ATTUNED_CELESTIAL_CRYSTAL,
                BlocksAS.ROCK_COLLECTOR_CRYSTAL.asItem(),
                BlocksAS.CELESTIAL_COLLECTOR_CRYSTAL.asItem(),
                BlocksAS.CELESTIAL_CRYSTAL_CLUSTER.asItem(),
                BlocksAS.GEM_CRYSTAL_CLUSTER.asItem()
        );

        registry.registerSubtypeInterpreter(ItemsAS.RESONATOR, (stack, context) -> ItemResonator.getUpgrades(stack)
                .stream()
                .map(ItemResonator.ResonatorUpgrade::getAppendix)
                .collect(Collectors.joining(",")));
        registry.registerSubtypeInterpreter(ItemsAS.MANTLE, (stack, context) -> Optional.ofNullable(ItemsAS.MANTLE.getConstellation(stack))
                .map(IConstellation::getSimpleName)
                .orElse("none"));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        IGuiHelper guiHelper = registry.getJeiHelpers().getGuiHelper();

        if (CATEGORIES.isEmpty()) {
            CATEGORIES.add(new CategoryAltar(CATEGORY_ALTAR_DISCOVERY, "altar_discovery", BlocksAS.ALTAR_DISCOVERY, guiHelper));
            CATEGORIES.add(new CategoryAltar(CATEGORY_ALTAR_ATTUNEMENT, "altar_attunement", BlocksAS.ALTAR_ATTUNEMENT, guiHelper));
            CATEGORIES.add(new CategoryAltar(CATEGORY_ALTAR_CONSTELLATION, "altar_constellation", BlocksAS.ALTAR_CONSTELLATION, guiHelper));
            CATEGORIES.add(new CategoryAltar(CATEGORY_ALTAR_TRAIT, "altar_trait", BlocksAS.ALTAR_RADIANCE, guiHelper));
            CATEGORIES.add(new CategoryInfuser(guiHelper));
            CATEGORIES.add(new CategoryLiquidInteraction(guiHelper));
            CATEGORIES.add(new CategoryTransmutation(guiHelper));
            CATEGORIES.add(new CategoryWell(guiHelper));
        }

        CATEGORIES.forEach(registry::addRecipeCategories);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registry) {
        CATEGORIES.forEach(category -> addCategoryRecipes(registry, category));
    }

    private static <T extends Recipe<?>> void addCategoryRecipes(IRecipeRegistration registry, JEICategory<T> category) {
        List<T> recipes = category.getRecipes();
        recipes.sort(Comparator.comparing(recipe -> recipe.getId().toString()));
        registry.addRecipes(category.getRecipeType(), recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registry) {
        registry.addRecipeCatalysts(CATEGORY_ALTAR_DISCOVERY, new ItemStack(BlocksAS.ALTAR_DISCOVERY));
        registry.addRecipeCatalysts(CATEGORY_ALTAR_ATTUNEMENT, new ItemStack(BlocksAS.ALTAR_ATTUNEMENT));
        registry.addRecipeCatalysts(CATEGORY_ALTAR_CONSTELLATION, new ItemStack(BlocksAS.ALTAR_CONSTELLATION));
        registry.addRecipeCatalysts(CATEGORY_ALTAR_TRAIT, new ItemStack(BlocksAS.ALTAR_RADIANCE));
        registry.addRecipeCatalysts(CATEGORY_INFUSER, new ItemStack(BlocksAS.INFUSER));
        registry.addRecipeCatalysts(CATEGORY_LIQUID_INTERACTION, new ItemStack(BlocksAS.CHALICE));
        registry.addRecipeCatalysts(CATEGORY_TRANSMUTATION, new ItemStack(BlocksAS.LENS));
        registry.addRecipeCatalysts(CATEGORY_WELL, new ItemStack(BlocksAS.WELL));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registry) {
        // PORT (1.20.1): the TieredAltarRecipeTransferHandler (the "+" auto-fill from inventory into
        // an open altar) depended on JEI INTERNAL classes (mezz.jei.config.ServerInfo, mezz.jei.network.*,
        // mezz.jei.transfer.RecipeTransferUtil) that are not part of the public API and were reorganized
        // in JEI 15.x. Recipe display works fully without it; re-add via the 15.x IRecipeTransferHandler /
        // IRecipeTransferInfo API (or a custom container-side handler) if the auto-transfer is wanted.
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return AstralSorcery.key("jei_integration");
    }
}
