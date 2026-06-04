/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration;

import hellfirepvp.astralsorcery.common.base.Mods;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.InterModComms;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IntegrationCurios
 * Created by HellFirePvP
 * Date: 12.08.2019 / 06:50
 */
public class IntegrationCurios {

    // NOTE: this class references the Curios API (top.theillusivec4.curios.*), provided as a
    // compileOnly dep. It is ONLY ever entered through Mods.CURIOS.executeIfPresent (see
    // CommonProxy / AmuletEnchantmentHelper), so it is never class-loaded when Curios is absent.
    // Curios 5.x dropped CuriosApi#getCuriosHelper(); the equivalent is now
    // getCuriosInventory(entity) -> ICuriosItemHandler#findFirstCurio(predicate).

    // The IMC SlotTypeMessage/SlotTypePreset path is deprecated-for-removal in Curios 5.x
    // (still functional in 5.14.1). The modern replacement is a datapack slot definition at
    // data/curios/slots/necklace.json; migrate there if a future Curios drops IMC slot reg.
    @SuppressWarnings("removal")
    public static void initIMC() {
        InterModComms.sendTo(Mods.CURIOS.getModId(), SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.NECKLACE.getMessageBuilder().build());
    }

    public static Optional<ImmutableTriple<String, Integer, ItemStack>> getCurio(Player player, Predicate<ItemStack> match) {
        return CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(handler -> handler.findFirstCurio(match))
                .map(result -> new ImmutableTriple<>(
                        result.slotContext().identifier(),
                        result.slotContext().index(),
                        result.stack()));
    }

}
