/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.base.Mods;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.perk.reader.*;
import hellfirepvp.astralsorcery.common.perk.type.PerkAttributeType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

import static hellfirepvp.astralsorcery.common.lib.PerkAttributeTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryPerkAttributeReaders
 * Created by HellFirePvP
 * Date: 25.08.2019 / 17:18
 */
public class RegistryPerkAttributeReaders {

    private RegistryPerkAttributeReaders() {}

    // PORT (1.20.1): see RegistryPerkAttributeTypes — custom forge registry populated via
    // RegisterEvent on the mod bus, with the imperative init() body kept intact.
    private static RegisterEvent.RegisterHelper<PerkAttributeReader> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryPerkAttributeReaders::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<PerkAttributeReader>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_PERK_ATTRIBUTE_READERS);
        event.register(key, helper -> {
            // PORT (1.20.1): Forge fires RegisterEvents alphabetically -> perk_attribute_readers fires
            // before perk_attribute_types; ensure the ATTR_TYPE_* holders are built first.
            RegistryPerkAttributeTypes.init();
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        add(new ReaderVanillaAttribute(ATTR_TYPE_MELEE_DAMAGE, ref("generic.attack_damage")).formatAsDecimal());
        add(new ReaderVanillaAttribute(ATTR_TYPE_HEALTH, ref("generic.max_health")));
        add(new ReaderVanillaAttribute(ATTR_TYPE_MOVESPEED, ref("generic.movement_speed")).formatAsDecimal());
        add(new ReaderVanillaAttribute(ATTR_TYPE_SWIMSPEED, ForgeMod.SWIM_SPEED).formatAsDecimal());
        add(new ReaderVanillaAttribute(ATTR_TYPE_ARMOR, ref("generic.armor")));
        add(new ReaderVanillaAttribute(ATTR_TYPE_ARMOR_TOUGHNESS, ref("generic.armor_toughness")));
        add(new ReaderVanillaAttribute(ATTR_TYPE_ATTACK_SPEED, ref("generic.attack_speed")).formatAsDecimal());
        add(new ReaderVanillaAttribute(ATTR_TYPE_REACH, ForgeMod.BLOCK_REACH).formatAsDecimal());
        add(new ReaderVanillaAttribute(ATTR_TYPE_LUCK, ref("generic.luck")).formatAsDecimal());
        add(new ReaderFlatAttribute(ATTR_TYPE_ALIGNMENT_CHARGE_MAXIMUM, 1000F)).formatAsDecimal();
        // PORT (1.20.1): ATTR_TYPE_MINING_SIZE is not registered yet (AttributeTypeMiningSize is
        // BlockUtils-gated) so its holder is null — re-add this reader once that type lands.
        //add(new ReaderFlatAttribute(ATTR_TYPE_MINING_SIZE, 0F));

        registerDefaultReader(ATTR_TYPE_INC_PERK_EFFECT);
        registerDefaultReader(ATTR_TYPE_INC_PERK_EXP);
        registerDefaultReader(ATTR_TYPE_ALIGNMENT_CHARGE_REGENERATION);
        registerDefaultReader(ATTR_TYPE_INC_CRIT_MULTIPLIER);
        registerDefaultReader(ATTR_TYPE_INC_ALL_ELEMENTAL_RESIST);
        registerDefaultReader(ATTR_TYPE_PROJ_DAMAGE);
        registerDefaultReader(ATTR_TYPE_PROJ_SPEED);
        registerDefaultReader(ATTR_TYPE_LIFE_RECOVERY);
        registerDefaultReader(ATTR_TYPE_POTION_DURATION);
        registerDefaultReader(ATTR_TYPE_INC_ENCH_EFFECT);
        registerDefaultReader(ATTR_TYPE_INC_DODGE);
        registerDefaultReader(ATTR_TYPE_INC_CRIT_CHANCE);
        registerDefaultReader(ATTR_TYPE_ATTACK_LIFE_LEECH);
        // PORT (1.20.1): ATTR_TYPE_INC_THORNS is not registered yet (AttributeTypeThorns is
        // DamageUtil/CommonProxy-gated) so its holder is null — re-add once that type lands.
        //registerDefaultReader(ATTR_TYPE_INC_THORNS);
        registerDefaultReader(ATTR_TYPE_COOLDOWN_REDUCTION);

        add(new ReaderBreakSpeed(ATTR_TYPE_INC_HARVEST_SPEED));
    }

    private static RegistryObject<Attribute> ref(String key) {
        return RegistryObject.create(new ResourceLocation(key), ForgeRegistries.ATTRIBUTES);
    }

    private static PerkAttributeReader registerDefaultReader(PerkAttributeType type) {
        if (type.isMultiplicative()) {
            return add(new ReaderPercentageAttribute(type));
        } else {
            return add(new ReaderAddedPercentage(type));
        }
    }

    private static <T extends PerkAttributeReader> T add(T reader) {
        activeHelper.register(reader.getRegistryName(), reader);
        return reader;
    }

}
