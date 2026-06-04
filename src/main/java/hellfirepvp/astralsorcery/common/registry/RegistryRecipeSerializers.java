/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.crafting.custom.RecipeDyeableChangeColor;
import hellfirepvp.astralsorcery.common.crafting.serializer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.RecipeSerializersAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryRecipeSerializers
 * Created by HellFirePvP
 * Date: 30.06.2019 / 23:32
 */
public class RegistryRecipeSerializers {

    private RegistryRecipeSerializers() {}

    // PORT (1.20.1): IRecipeSerializer -> RecipeSerializer; the getRegistryName()/RegistryPrimer flow
    // is replaced by RegisterEvent on the RECIPE_SERIALIZERS registry with the explicit name constants.
    private static RegisterEvent.RegisterHelper<RecipeSerializer<?>> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryRecipeSerializers::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.RECIPE_SERIALIZERS, helper -> {
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        WELL_LIQUEFACTION_SERIALIZER = register(WELL_LIQUEFACTION, new WellRecipeSerializer());
        LIQUID_INFUSION_SERIALIZER = register(LIQUID_INFUSION, new LiquidInfusionSerializer());
        BLOCK_TRANSMUTATION_SERIALIZER = register(BLOCK_TRANSMUTATION, new BlockTransmutationSerializer());
        ALTAR_RECIPE_SERIALIZER = register(SIMPLE_ALTAR_CRAFTING, new SimpleAltarRecipeSerializer());
        LIQUID_INTERACTION_SERIALIZER = register(LIQUID_INTERACTION, new LiquidInteractionSerializer());

        CUSTOM_CHANGE_WAND_COLOR_SERIALIZER = register(CUSTOM_CHANGE_WAND_COLOR, new RecipeDyeableChangeColor.IlluminationWandColorSerializer());
        // PORT (1.20.1): CUSTOM_CHANGE_GATEWAY_COLOR_SERIALIZER gated on the Celestial Gateway block cluster.
        // CUSTOM_CHANGE_GATEWAY_COLOR_SERIALIZER = register(CUSTOM_CHANGE_GATEWAY_COLOR, new RecipeDyeableChangeColor.CelestialGatewayColorSerializer());
    }

    private static <T extends RecipeSerializer<?>> T register(ResourceLocation name, T serializer) {
        activeHelper.register(name, serializer);
        return serializer;
    }

}
