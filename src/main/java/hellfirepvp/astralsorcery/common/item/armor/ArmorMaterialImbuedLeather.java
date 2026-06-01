/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.item.armor;

import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ArmorMaterialImbuedLeather
 * Created by HellFirePvP
 * Date: 17.02.2020 / 19:16
 */
public class ArmorMaterialImbuedLeather implements ArmorMaterial {

    // PORT (1.20.1): CommonProxy used to hold the single instance; expose it here directly
    // so ItemMantle can reference it without the (cut) CommonProxy registration monolith.
    public static final ArmorMaterialImbuedLeather INSTANCE = new ArmorMaterialImbuedLeather();

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return 486;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return type == ArmorItem.Type.CHESTPLATE ? 7 : 0;
    }

    @Override
    public int getEnchantmentValue() {
        return 24;
    }

    @Override
    public SoundEvent getEquipSound() {
        return ArmorMaterials.LEATHER.getEquipSound();
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ItemsAS.STARDUST);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public String getName() {
        return "imbued_leather";
    }

    @Override
    public float getToughness() {
        return 1.5F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0F;
    }
}
