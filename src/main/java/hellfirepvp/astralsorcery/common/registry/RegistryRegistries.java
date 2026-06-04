/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

// PORT (reduced-foundation): element-type imports + their registry creations are
// re-added one-by-one as each subsystem lands. Only PropertyUsage is ported so far.
import hellfirepvp.astralsorcery.common.constellation.ConstellationRegistry;
import hellfirepvp.astralsorcery.common.constellation.IConstellation;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffectProvider;
import hellfirepvp.astralsorcery.common.constellation.engraving.EngravingEffect;
import hellfirepvp.astralsorcery.common.constellation.mantle.MantleEffect;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.effect.AltarRecipeEffect;
import hellfirepvp.astralsorcery.common.crystal.CrystalProperty;
import hellfirepvp.astralsorcery.common.crystal.calc.PropertyUsage;
import hellfirepvp.astralsorcery.common.perk.PerkConverter;
import hellfirepvp.astralsorcery.common.perk.modifier.PerkAttributeModifier;
import hellfirepvp.astralsorcery.common.perk.reader.PerkAttributeReader;
import hellfirepvp.astralsorcery.common.perk.type.PerkAttributeType;
//import hellfirepvp.astralsorcery.common.perk.type.PerkAttributeTypeHelper;
import hellfirepvp.astralsorcery.common.structure.types.StructureType;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegistryBuilder;

import static hellfirepvp.astralsorcery.common.lib.RegistriesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryRegistries
 * Created by HellFirePvP
 * Date: 02.06.2019 / 09:18
 */
// Yea don't worry, i'm also having second thoughts at this naming
public class RegistryRegistries {

    private RegistryRegistries() {}

    // PORT: 1.20.1 custom-forge-registry creation rewrite.
    // - RegistryEvent.NewRegistry -> net.minecraftforge.registries.NewRegistryEvent (a mod-bus event).
    // - RegistryBuilder.create() is now package-private; instead call event.create(builder[, callback]).
    //   The two-arg overload's Consumer<IForgeRegistry<V>> fires when the registry is created, so we
    //   keep the RegistriesAS fields as plain IForgeRegistry<T> (no Supplier ripple to ~29 consumers).
    // - RegistryBuilder.setType(Class) was REMOVED (no longer needed).
    // - IForgeRegistry.AddCallback signature changed to
    //   onAdd(IForgeRegistryInternal, RegistryManager, int, ResourceKey<V>, V oldObj, V newObj);
    //   re-wire the constellation add-callback when ConstellationRegistry is ported.
    public static void buildRegistries(NewRegistryEvent event) {
        // PORT (1.20.1): AddCallback#onAdd(owner, stage, id, key, V obj, V oldObj) — the newly-added
        // object is the 5th param; the 6th is the (nullable) PREVIOUS value. Bind the 5th (obj); binding
        // the last param passed oldObj (null on a fresh add) -> addConstellation(null) NPE.
        event.create(new RegistryBuilder<IConstellation>()
                .setName(REGISTRY_NAME_CONSTELLATIONS)
                .add((IForgeRegistry.AddCallback<IConstellation>) (owner, stage, id, key, obj, oldObj) ->
                        ConstellationRegistry.addConstellation(obj))
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_CONSTELLATIONS = reg);

        event.create(new RegistryBuilder<ConstellationEffectProvider>()
                .setName(REGISTRY_NAME_CONSTELLATION_EFFECTS)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_CONSTELLATION_EFFECT = reg);

        event.create(new RegistryBuilder<MantleEffect>()
                .setName(REGISTRY_NAME_MANTLE_EFFECTS)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_MANTLE_EFFECT = reg);

        event.create(new RegistryBuilder<EngravingEffect>()
                .setName(REGISTRY_NAME_ENGRAVING_EFFECT)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_ENGRAVING_EFFECT = reg);

        event.create(new RegistryBuilder<PerkConverter>()
                .setName(REGISTRY_NAME_PERK_ATTRIBUTE_CONVERTERS)
                .disableSaving()
                .disableOverrides()
                .allowModification(),
            reg -> REGISTRY_PERK_ATTRIBUTE_CONVERTERS = reg);

        event.create(new RegistryBuilder<PerkAttributeModifier>()
                .setName(REGISTRY_NAME_PERK_CUSTOM_MODIFIERS)
                .disableSaving()
                .disableOverrides()
                .allowModification(),
            reg -> REGISTRY_PERK_CUSTOM_MODIFIERS = reg);

        event.create(new RegistryBuilder<StructureType>()
                .setName(REGISTRY_NAME_STRUCTURE_TYPES)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_STRUCTURE_TYPES = reg);

        event.create(new RegistryBuilder<PerkAttributeType>()
                .setName(REGISTRY_NAME_PERK_ATTRIBUTE_TYPES)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_PERK_ATTRIBUTE_TYPES = reg);

        event.create(new RegistryBuilder<PerkAttributeReader>()
                .setName(REGISTRY_NAME_PERK_ATTRIBUTE_READERS)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_PERK_ATTRIBUTE_READERS = reg);

        event.create(new RegistryBuilder<CrystalProperty>()
                .setName(REGISTRY_NAME_CRYSTAL_PROPERTIES)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_CRYSTAL_PROPERTIES = reg);

        event.create(new RegistryBuilder<PropertyUsage>()
                .setName(REGISTRY_NAME_CRYSTAL_USAGES)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_CRYSTAL_USAGES = reg);

        event.create(new RegistryBuilder<AltarRecipeEffect>()
                .setName(REGISTRY_NAME_ALTAR_EFFECTS)
                .disableSaving()
                .disableOverrides(),
            reg -> REGISTRY_ALTAR_EFFECTS = reg);
    }

}
