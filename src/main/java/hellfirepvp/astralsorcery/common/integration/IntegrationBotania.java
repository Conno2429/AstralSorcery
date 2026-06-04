/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.integration;

import hellfirepvp.astralsorcery.common.util.item.ItemUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.item.BlockProvider;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: IntegrationBotania
 * Created by Penrif
 * Date: 12.26.2020 / 16:45
 */
public class IntegrationBotania {

    // NOTE: references the Botania API (vazkii.botania.*), a compileOnly dep. Only ever entered via
    // Mods.BOTANIA.isPresent()-guarded calls in ItemUtils, so it never class-loads when Botania is
    // absent. Botania 1.20.x reworked block-providers: the old item-implemented IBlockProvider is now
    // a capability (BotaniaForgeCapabilities.BLOCK_PROVIDER) queried off the ItemStack, and the
    // getBlockCount/provideBlock methods dropped the separate provider-stack argument.

    public static Collection<ItemStack> findProvidersProvidingItems(Player player, ItemStack match) {
        List<ItemStack> stacksOut = new LinkedList<>();

        // Botania can only supply blocks, so let's filter that out first.
        if (!(match.getItem() instanceof BlockItem)) {
            return stacksOut;
        }
        Block matchBlock = ((BlockItem) match.getItem()).getBlock();

        IItemHandler handler = player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(ItemUtils.EMPTY_INVENTORY);
        for (int j = 0; j < handler.getSlots(); j++) {
            ItemStack s = handler.getStackInSlot(j);
            BlockProvider provider = s.getCapability(BotaniaForgeCapabilities.BLOCK_PROVIDER).orElse(null);
            if (provider != null) {
                int blockCount = provider.getBlockCount(player, ItemStack.EMPTY, matchBlock);
                if (blockCount == -1) {
                    // Used by rods to indicate infinite. That doesn't suit our needs, so let's just report a lot.
                    blockCount = 9001;
                }
                if (blockCount > 0) {
                    stacksOut.add(ItemUtils.copyStackWithSize(s, blockCount));
                }
            }
        }
        return stacksOut;
    }

    public static boolean consumeFromPlayerInventory(Player player, ItemStack requestingItemStack, ItemStack toConsume, boolean simulate) {
        // Botania can only supply blocks, so let's filter that out first.
        if (!(toConsume.getItem() instanceof BlockItem)) {
            return false;
        }

        Block consumeBlock = ((BlockItem) toConsume.getItem()).getBlock();
        IItemHandler handler = player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(ItemUtils.EMPTY_INVENTORY);
        for (int j = 0; j < handler.getSlots(); j++) {
            ItemStack s = handler.getStackInSlot(j);
            BlockProvider provider = s.getCapability(BotaniaForgeCapabilities.BLOCK_PROVIDER).orElse(null);
            if (provider != null) {
                int blockCount = provider.getBlockCount(player, requestingItemStack, consumeBlock);
                if (blockCount == -1 || blockCount > toConsume.getCount()) {
                    for (int i = 0; i < toConsume.getCount(); i++) {
                        if (!provider.provideBlock(player, requestingItemStack, consumeBlock, !simulate)) {
                            return false;
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }

}
