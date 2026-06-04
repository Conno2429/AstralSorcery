/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.crafting.recipe.*;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.effect.*;
import hellfirepvp.astralsorcery.common.crafting.helper.ResolvingRecipeType;
import hellfirepvp.astralsorcery.common.crafting.nojson.AttunementCraftingRegistry;
import hellfirepvp.astralsorcery.common.crafting.nojson.LiquidStarlightCraftingRegistry;
import hellfirepvp.astralsorcery.common.crafting.nojson.WorldFreezingRegistry;
import hellfirepvp.astralsorcery.common.crafting.nojson.WorldMeltableRegistry;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.util.NameUtil;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.AltarRecipeEffectsAS.*;
import static hellfirepvp.astralsorcery.common.lib.RecipeTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryRecipeTypes
 * Created by HellFirePvP
 * Date: 13.08.2019 / 19:10
 */
public class RegistryRecipeTypes {

    private RegistryRecipeTypes() {}

    // PORT (1.20.1): two registries are populated here via RegisterEvent on the mod bus —
    // (1) the vanilla RECIPE_TYPE registry: ResolvingRecipeType self-registers in its ctor
    //     (Registry.register(BuiltInRegistries.RECIPE_TYPE, ..)), so init() just instantiates the
    //     types while that registry is unfrozen; and
    // (2) the custom AS altar-effect registry (RegistriesAS.REGISTRY_ALTAR_EFFECTS, created in
    //     RegistryRegistries#buildRegistries) — populated through the RegisterHelper.
    private static RegisterEvent.RegisterHelper<AltarRecipeEffect> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryRecipeTypes::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        if (Registries.RECIPE_TYPE.equals(event.getRegistryKey())) {
            init();
            // PORT (1.20.1): bind the recipe types created in init() via the RegisterHelper instead of a
            // direct Registry.register (which hits the frozen RECIPE_TYPE registry).
            for (ResolvingRecipeType<?, ?, ?> recipeType : ResolvingRecipeType.getCreated()) {
                event.register(Registries.RECIPE_TYPE, recipeType.getRegistryName(), recipeType::getType);
            }
        }

        ResourceKey<Registry<AltarRecipeEffect>> altarKey =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_ALTAR_EFFECTS);
        event.register(altarKey, helper -> {
            activeHelper = helper;
            try {
                initAltarEffects();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        TYPE_WELL = new ResolvingRecipeType<>("well", WellLiquefaction.class, (recipe, context) -> recipe.matches(context.getInput()));
        TYPE_INFUSION = new ResolvingRecipeType<>("infusion", LiquidInfusion.class, (recipe, context) ->
                recipe.matches(context.getInfuser(), context.getCrafter(), context.getSide()));
        TYPE_BLOCK_TRANSMUTATION = new ResolvingRecipeType<>("block_transmutation", BlockTransmutation.class, (recipe, context) ->
                recipe.matches(context.getWorld(), context.getPos(), context.getState(), context.getConstellation()));
        TYPE_ALTAR = new ResolvingRecipeType<>("altar", SimpleAltarRecipe.class, (recipe, context) ->
                recipe.matches(context.getSide(), context.getCrafter(), context.getAltar(), context.ignoreStarlightRequirement()));
        TYPE_LIQUID_INTERACTION = new ResolvingRecipeType<>("liquid_interaction", LiquidInteraction.class, (recipe, context) ->
                recipe.matches(context.getContentTank1(), context.getContentTank2()));

        //Other, non-json recipes/recipe-ish conversions
        LiquidStarlightCraftingRegistry.INSTANCE.init();
        AttunementCraftingRegistry.INSTANCE.init();
        WorldMeltableRegistry.INSTANCE.init();
        WorldFreezingRegistry.INSTANCE.init();
    }

    public static void initAltarEffects() {
        BUILTIN_ATTUNEMENT_SPARKLE = registerEffect(new BuiltInEffectAttunementSparkle());
        BUILTIN_CONSTELLATION_LINES = registerEffect(new BuiltInEffectConstellationLines());
        BUILTIN_CONSTELLATION_FINISH = registerEffect(new BuiltInEffectConstellationFinish());
        BUILTIN_DISCOVERY_CENTRAL_BEAM = registerEffect(new BuiltInEffectDiscoveryCentralBeam());
        BUILTIN_TRAIT_FOCUS_CIRCLE = registerEffect(new BuiltInEffectTraitFocusCircle());
        BUILTIN_TRAIT_RELAY_HIGHLIGHT = registerEffect(new BuiltInEffectTraitRelayHighlight());

        ALTAR_DEFAULT_LIGHTBEAM = registerEffect(new EffectAltarDefaultLightbeams());
        ALTAR_DEFAULT_SPARKLE = registerEffect(new EffectAltarDefaultSparkle());
        ALTAR_FOCUS_SPARKLE = registerEffect(new EffectAltarFocusSparkle());
        ALTAR_RANDOM_SPARKLE = registerEffect(new EffectAltarRandomSparkle());
        FOCUS_DUST_SWIRL = registerEffect(new EffectFocusDustSwirl());
        FOCUS_EDGE = registerEffect(new EffectFocusEdge());
        GATEWAY_EDGE = registerEffect(new EffectGatewayEdge());
        LARGE_DUST_SWIRL = registerEffect(new EffectLargeDustSwirl());
        LIQUID_BURST = registerEffect(new EffectLiquidBurst());
        LUMINESCENCE_FLARE = registerEffect(new EffectLuminescenceFlare());
        PILLAR_LIGHTBEAMS = registerEffect(new EffectPillarLightbeams());
        PILLAR_SPARKLE = registerEffect(new EffectPillarSparkle());
        UPGRADE_ALTAR = registerEffect(new EffectUpgradeAltar());
        VORTEX_PLANE = registerEffect(new EffectVortexPlane());
    }

    private static <T extends AltarRecipeEffect> T registerEffect(T recipeEffect) {
        recipeEffect.setRegistryName(NameUtil.fromClass(recipeEffect, "Effect"));
        activeHelper.register(recipeEffect.getRegistryName(), recipeEffect);
        return recipeEffect;
    }

}
