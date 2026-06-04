/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import com.mojang.serialization.Codec;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.loot.*;
import hellfirepvp.astralsorcery.common.loot.global.LootModifierPerkVoidTrash;
import hellfirepvp.astralsorcery.common.loot.global.LootModifierScorchingHeat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.LootAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryLoot
 * Created by HellFirePvP
 * Date: 20.07.2019 / 21:48
 */
public class RegistryLoot {

    private RegistryLoot() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryLoot::onRegisterFunctions);
        modEventBus.addListener(RegistryLoot::onRegisterModifiers);
    }

    private static void onRegisterFunctions(RegisterEvent event) {
        event.register(Registries.LOOT_FUNCTION_TYPE, helper -> {
            Functions.LINEAR_LUCK_BONUS = registerFunction(helper, new LinearLuckBonus.Serializer(), AstralSorcery.key("linear_luck_bonus"));
            Functions.RANDOM_CRYSTAL_PROPERTIES = registerFunction(helper, new RandomCrystalProperty.Serializer(), AstralSorcery.key("random_crystal_property"));
            Functions.COPY_CRYSTAL_PROPERTIES = registerFunction(helper, new CopyCrystalProperties.Serializer(), AstralSorcery.key("copy_crystal_properties"));
            Functions.COPY_CONSTELLATION = registerFunction(helper, new CopyConstellation.Serializer(), AstralSorcery.key("copy_constellation"));
            Functions.COPY_GATEWAY_COLOR = registerFunction(helper, new CopyGatewayColor.Serializer(), AstralSorcery.key("copy_gateway_color"));
        });
    }

    private static void onRegisterModifiers(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, helper -> {
            helper.register(AstralSorcery.key("scorching_heat"), LootModifierScorchingHeat.CODEC);
            helper.register(AstralSorcery.key("perk_void_trash"), LootModifierPerkVoidTrash.CODEC);
        });
    }

    private static LootItemFunctionType registerFunction(RegisterEvent.RegisterHelper<LootItemFunctionType> helper,
                                                         Serializer<? extends LootItemFunction> serializer, ResourceLocation key) {
        LootItemFunctionType type = new LootItemFunctionType(serializer);
        helper.register(key, type);
        return type;
    }
}
