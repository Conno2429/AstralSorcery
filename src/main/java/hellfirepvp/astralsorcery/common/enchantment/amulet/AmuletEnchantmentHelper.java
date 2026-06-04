/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.enchantment.amulet;

import hellfirepvp.astralsorcery.common.enchantment.dynamic.DynamicEnchantmentHelper;
import hellfirepvp.astralsorcery.common.integration.IntegrationCurios;
import hellfirepvp.astralsorcery.common.item.ItemEnchantmentAmulet;
import hellfirepvp.astralsorcery.common.util.item.ItemComparator;
import hellfirepvp.astralsorcery.common.util.nbt.NBTHelper;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.commons.lang3.tuple.ImmutableTriple;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AmuletEnchantmentHelper
 * Created by HellFirePvP
 * Date: 11.08.2019 / 20:25
 */
public class AmuletEnchantmentHelper {

    public static final String KEY_AS_OWNER = "AS_Amulet_Holder";

    public static void removeAmuletTagsAndCleanup(Player player, boolean keepEquipped) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.items.size(); i++) {
            if (i == inv.selected && keepEquipped) {
                continue;
            }
            removeAmuletOwner(inv.items.get(i));
        }
        removeAmuletOwner(player.containerMenu.getCarried());
        if (!keepEquipped) {
            for (int i = 0; i < inv.armor.size(); i++) {
                removeAmuletOwner(inv.armor.get(i));
            }
            for (int i = 0; i < inv.offhand.size(); i++) {
                removeAmuletOwner(inv.offhand.get(i));
            }
        }
    }

    @Nonnull
    private static UUID getWornPlayerUUID(ItemStack anyTool) {
        if (DynamicEnchantmentHelper.canHaveDynamicEnchantment(anyTool) && anyTool.hasTag()) {
            return NBTHelper.getUUID(anyTool.getTag(), KEY_AS_OWNER, Util.NIL_UUID);
        }
        return Util.NIL_UUID;
    }

    public static void applyAmuletOwner(ItemStack tool, Player wearer) {
        if (DynamicEnchantmentHelper.canHaveDynamicEnchantment(tool)) {
            tool.getOrCreateTag().putUUID(KEY_AS_OWNER, wearer.getUUID());
        }
    }

    private static void removeAmuletOwner(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return;
        }
        NBTHelper.removeUUID(stack.getTag(), KEY_AS_OWNER);
        if (stack.getTag().isEmpty()) {
            stack.setTag(null);
        }
    }

    @Nullable
    public static Player getPlayerHavingTool(ItemStack anyTool) {
        UUID plUUID = getWornPlayerUUID(anyTool);
        if (plUUID.getLeastSignificantBits() == 0 && plUUID.getMostSignificantBits() == 0) {
            return null;
        }
        Player player;
        if (EffectiveSide.get() == LogicalSide.CLIENT) {
            player = resolvePlayerClient(plUUID);
        } else {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return null;
            }
            player = server.getPlayerList().getPlayer(plUUID);
        }
        if (player == null) {
            return null;
        }

        int originalDamage = anyTool.getDamageValue(); //Save the original damage on the tool

        //Check if the player actually wears/carries the tool
        boolean foundTool = false;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            anyTool.setDamageValue(stack.getDamageValue()); //Make sure the damages are equal before comparing
            if (ItemComparator.compare(stack, anyTool, ItemComparator.Clause.Sets.ITEMSTACK_STRICT)) {
                foundTool = true;
                break;
            }
        }
        anyTool.setDamageValue(originalDamage); //Reset original damage on the tool
        if (!foundTool) return null;

        return player;
    }

    @Nullable
    static Tuple<ItemStack, Player> getWornAmulet(ItemStack anyTool) {
        Player player = getPlayerHavingTool(anyTool);
        if (player == null) return null;

        Optional<ImmutableTriple<String, Integer, ItemStack>> curios =
                IntegrationCurios.getCurio(player, (stack) -> stack.getItem() instanceof ItemEnchantmentAmulet);
        return curios.map(trpl -> new Tuple<>(trpl.right, player)).orElse(null);
    }

    @OnlyIn(Dist.CLIENT)
    private static Player resolvePlayerClient(UUID plUUID) {
        Level w = Minecraft.getInstance().level;
        return w == null ? null : w.getPlayerByUUID(plUUID);
    }

}
