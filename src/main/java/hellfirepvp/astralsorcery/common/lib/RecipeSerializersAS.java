/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.lib;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.crafting.custom.RecipeDyeableChangeColor;
import hellfirepvp.astralsorcery.common.crafting.serializer.BlockTransmutationSerializer;
import hellfirepvp.astralsorcery.common.crafting.serializer.SimpleAltarRecipeSerializer;
import hellfirepvp.astralsorcery.common.crafting.serializer.WellRecipeSerializer;
// PORT (1.20.1): the remaining recipe serializer impls (crafting.serializer.*) + the gateway dye
// serializer are not yet in the build cut; their holder fields are commented below until they land.
import net.minecraft.resources.ResourceLocation;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RecipeSerializersAS
 * Created by HellFirePvP
 * Date: 30.06.2019 / 23:32
 */
public class RecipeSerializersAS {

    private RecipeSerializersAS() {}

    public static final ResourceLocation WELL_LIQUEFACTION = AstralSorcery.key("lightwell");
    public static final ResourceLocation LIQUID_INFUSION = AstralSorcery.key("infuser");
    public static final ResourceLocation BLOCK_TRANSMUTATION = AstralSorcery.key("block_transmutation");
    public static final ResourceLocation SIMPLE_ALTAR_CRAFTING = AstralSorcery.key("altar");
    public static final ResourceLocation LIQUID_INTERACTION = AstralSorcery.key("liquid_interaction");

    public static final ResourceLocation CUSTOM_CHANGE_WAND_COLOR = AstralSorcery.key("change_wand_color");
    public static final ResourceLocation CUSTOM_CHANGE_GATEWAY_COLOR = AstralSorcery.key("change_gateway_color");

    // PORT (1.20.1): hoisted live — these serializer impls have landed in the build cut.
    public static SimpleAltarRecipeSerializer ALTAR_RECIPE_SERIALIZER;
    public static BlockTransmutationSerializer BLOCK_TRANSMUTATION_SERIALIZER;
    public static WellRecipeSerializer WELL_LIQUEFACTION_SERIALIZER;
    public static hellfirepvp.astralsorcery.common.crafting.serializer.LiquidInteractionSerializer LIQUID_INTERACTION_SERIALIZER;

    /* PORT (1.20.1): restore with the remaining crafting.serializer.* impls.
    public static LiquidInfusionSerializer LIQUID_INFUSION_SERIALIZER;
    */

    public static RecipeDyeableChangeColor.IlluminationWandColorSerializer CUSTOM_CHANGE_WAND_COLOR_SERIALIZER;
    // PORT (1.20.1): restore with the Celestial Gateway block cluster.
    //public static RecipeDyeableChangeColor.CelestialGatewayColorSerializer CUSTOM_CHANGE_GATEWAY_COLOR_SERIALIZER;

}
