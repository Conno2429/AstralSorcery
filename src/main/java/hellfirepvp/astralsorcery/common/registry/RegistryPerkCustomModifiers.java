/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.data.research.PlayerProgress;
import hellfirepvp.astralsorcery.common.lib.PerkAttributeTypesAS;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.perk.modifier.PerkAttributeModifier;
import hellfirepvp.astralsorcery.common.perk.type.ModifierType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.PerkCustomModifiersAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryPerkCustomModifiers
 * Created by HellFirePvP
 * Date: 14.08.2020 / 17:11
 */
public class RegistryPerkCustomModifiers {

    private RegistryPerkCustomModifiers() {}

    // PORT (1.20.1): see RegistryPerkAttributeTypes — custom forge registry populated via
    // RegisterEvent on the mod bus, with the imperative init() body kept intact.
    private static RegisterEvent.RegisterHelper<PerkAttributeModifier> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryPerkCustomModifiers::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        ResourceKey<Registry<PerkAttributeModifier>> key =
                ResourceKey.createRegistryKey(RegistriesAS.REGISTRY_NAME_PERK_CUSTOM_MODIFIERS);
        event.register(key, helper -> {
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        FOCUS_GELU = register(new PerkAttributeModifier(AstralSorcery.key("focus_gelu"),
                PerkAttributeTypesAS.ATTR_TYPE_INC_PERK_EFFECT, ModifierType.ADDED_MULTIPLY, 0.02F) {
            @Override
            protected void initModifier() {
                super.initModifier();

                this.setAbsolute();
            }

            @Override
            public float getValue(Player player, PlayerProgress progress) {
                return getRawValue() * progress.getPerkData().getEffectGrantingPerks().size();
            }

            @Override
            public boolean hasDisplayString() {
                return false;
            }
        });
        FOCUS_ULTERIA = register(new PerkAttributeModifier(AstralSorcery.key("focus_ulteria"),
                PerkAttributeTypesAS.ATTR_TYPE_INC_PERK_EXP, ModifierType.STACKING_MULTIPLY, 1F + 0.05F) {
            @Override
            protected void initModifier() {
                super.initModifier();

                this.setAbsolute();
            }

            @Override
            public float getValue(Player player, PlayerProgress progress) {
                LogicalSide side = player.level().isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER;
                return 1F + (0.05F * progress.getPerkData().getAvailablePerkPoints(player, side));
            }

            @Override
            public boolean hasDisplayString() {
                return false;
            }
        });
        FOCUS_VORUX = register(new PerkAttributeModifier(AstralSorcery.key("focus_vorux"),
                PerkAttributeTypesAS.ATTR_TYPE_INC_PERK_EFFECT, ModifierType.ADDED_MULTIPLY, 0.01F) {
            @Override
            protected void initModifier() {
                super.initModifier();

                this.setAbsolute();
            }

            @Override
            public float getValue(Player player, PlayerProgress progress) {
                return getRawValue() * progress.getPerkData().getEffectGrantingPerks().size();
            }

            @Override
            public boolean hasDisplayString() {
                return false;
            }
        });
    }

    private static <T extends PerkAttributeModifier> T register(T modifier) {
        activeHelper.register(modifier.getRegistryName(), modifier);
        return modifier;
    }
}
