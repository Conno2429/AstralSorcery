/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.item.useables;

import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import hellfirepvp.astralsorcery.common.util.item.ItemUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ItemPerkSeal
 * Created by HellFirePvP
 * Date: 09.08.2019 / 07:15
 */
public class ItemPerkSeal extends Item {

    public ItemPerkSeal() {
        super(new Properties()
                .stacksTo(16));
    }

    public static int getPlayerSealCount(Player player) {
        LazyOptional<IItemHandler> cap = player.getCapability(ForgeCapabilities.ITEM_HANDLER);
        return getPlayerSealCount(cap.orElse(null));
    }

    public static int getPlayerSealCount(IItemHandler inv) {
        if (inv == null) {
            return 0;
        }
        return ItemUtils.findItemsInInventory(inv, new ItemStack(ItemsAS.PERK_SEAL), false)
                .stream().mapToInt(ItemStack::getCount).sum();
    }

    public static boolean useSeal(Player player, boolean simulate) {
        return useSeal((IItemHandlerModifiable) player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null), simulate);
    }

    public static boolean useSeal(IItemHandlerModifiable inv, boolean simulate) {
        if (inv == null) {
            return false;
        }
        return ItemUtils.consumeFromInventory(inv, new ItemStack(ItemsAS.PERK_SEAL), simulate);
    }

}
