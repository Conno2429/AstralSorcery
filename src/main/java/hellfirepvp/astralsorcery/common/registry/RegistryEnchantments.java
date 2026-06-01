/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.enchantment.EnchantmentNightVision;
import hellfirepvp.astralsorcery.common.enchantment.EnchantmentScorchingHeat;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static hellfirepvp.astralsorcery.common.lib.EnchantmentsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryEnchantments
 * Created by HellFirePvP
 * Date: 02.05.2020 / 12:43
 */
public class RegistryEnchantments {

    private RegistryEnchantments() {}

    // PORT (1.20.1): the RegistryPrimer + setRegistryName flow is removed; enchantments now
    // register through a DeferredRegister on the mod bus. Each enchantment is built lazily by
    // its factory during registry population, which is also when the EnchantmentsAS holder
    // field (kept a plain mutable static) is assigned.
    private static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, AstralSorcery.MODID);

    /**
     * @see hellfirepvp.astralsorcery.common.loot.global.LootModifierScorchingHeat
     */
    public static void register(IEventBus modEventBus) {
        register("night_vision", EnchantmentNightVision::new, v -> NIGHT_VISION = v);
        register("scorching_heat", EnchantmentScorchingHeat::new, v -> SCORCHING_HEAT = v);

        ENCHANTMENTS.register(modEventBus);
    }

    private static void register(String name, Supplier<? extends Enchantment> factory, Consumer<Enchantment> holder) {
        ENCHANTMENTS.register(name, () -> {
            Enchantment enchantment = factory.get();
            holder.accept(enchantment);
            return enchantment;
        });
    }

}
