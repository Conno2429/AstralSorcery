/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.crafting.helper.ingredient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import hellfirepvp.astralsorcery.common.lib.IngredientSerializersAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: CrystalIngredient
 * Created by HellFirePvP
 * Date: 28.09.2019 / 10:03
 */
public class CrystalIngredient extends Ingredient {

    private final boolean hasToBeAttuned, hasToBeCelestial, canBeAttuned, canBeCelestialCrystal;

    public CrystalIngredient(boolean hasToBeAttuned, boolean hasToBeCelestial) {
        this(hasToBeAttuned, hasToBeCelestial, true, true);
    }

    public CrystalIngredient(boolean hasToBeAttuned, boolean hasToBeCelestial, boolean canBeAttuned, boolean canBeCelestialCrystal) {
        super(getItems(hasToBeAttuned, hasToBeCelestial, canBeAttuned, canBeCelestialCrystal));
        this.hasToBeAttuned = hasToBeAttuned;
        this.hasToBeCelestial = hasToBeCelestial;
        this.canBeAttuned = canBeAttuned;
        this.canBeCelestialCrystal = canBeCelestialCrystal;
    }

    private static Stream<? extends Ingredient.Value> getItems(boolean hasToBeAttuned, boolean hasToBeCelestial, boolean canBeAttuned, boolean canBeCelestialCrystal) {
        if (hasToBeAttuned) {
            canBeAttuned = true;
        }
        if (hasToBeCelestial) {
             canBeCelestialCrystal = true;
        }

        List<ItemStack> stacks = new ArrayList<>();
        if (hasToBeAttuned) {
            if (hasToBeCelestial) {
                stacks.add(new ItemStack(ItemsAS.ATTUNED_CELESTIAL_CRYSTAL));
            } else {
                stacks.add(new ItemStack(ItemsAS.ATTUNED_ROCK_CRYSTAL));
                if (canBeCelestialCrystal) {
                    stacks.add(new ItemStack(ItemsAS.ATTUNED_CELESTIAL_CRYSTAL));
                }
            }
        } else {
            if (hasToBeCelestial) {
                stacks.add(new ItemStack(ItemsAS.CELESTIAL_CRYSTAL));
                if (canBeAttuned) {
                    stacks.add(new ItemStack(ItemsAS.ATTUNED_CELESTIAL_CRYSTAL));
                }
            } else {
                stacks.add(new ItemStack(ItemsAS.ROCK_CRYSTAL));
                if (canBeCelestialCrystal) {
                    stacks.add(new ItemStack(ItemsAS.CELESTIAL_CRYSTAL));
                }
                if (canBeAttuned) {
                    stacks.add(new ItemStack(ItemsAS.ATTUNED_ROCK_CRYSTAL));
                    stacks.add(new ItemStack(ItemsAS.ATTUNED_CELESTIAL_CRYSTAL));
                }
            }
        }
        // PORT (1.20.1): Forge's StackList was removed; emit one vanilla ItemValue per stack
        // (Ingredient OR-combines its values, preserving the "matches any of these crystals" behaviour).
        return stacks.stream().map(Ingredient.ItemValue::new);
    }

    public boolean hasToBeAttuned() {
        return hasToBeAttuned;
    }

    public boolean hasToBeCelestial() {
        return hasToBeCelestial;
    }

    public boolean canBeAttuned() {
        return canBeAttuned;
    }

    public boolean canBeCelestialCrystal() {
        return canBeCelestialCrystal;
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("type", CraftingHelper.getID(IngredientSerializersAS.CRYSTAL_SERIALIZER).toString());
        object.addProperty("hasToBeAttuned", this.hasToBeAttuned());
        object.addProperty("hasToBeCelestial", this.hasToBeCelestial());
        object.addProperty("canBeAttuned", this.canBeAttuned());
        object.addProperty("canBeCelestialCrystal", this.canBeCelestialCrystal());
        return object;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return IngredientSerializersAS.CRYSTAL_SERIALIZER;
    }
}
