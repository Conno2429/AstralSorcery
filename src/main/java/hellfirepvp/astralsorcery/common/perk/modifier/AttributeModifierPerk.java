/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.perk.modifier;

import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.data.research.ResearchHelper;
import hellfirepvp.astralsorcery.common.lib.RegistriesAS;
import hellfirepvp.astralsorcery.common.perk.source.AttributeModifierProvider;
import hellfirepvp.astralsorcery.common.perk.type.ModifierType;
import hellfirepvp.astralsorcery.common.perk.type.PerkAttributeType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.GsonHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.LogicalSide;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AttributeModifierPerk
 * Created by HellFirePvP
 * Date: 08.08.2019 / 18:11
 */
//Usable for most/many cases. Handles also all basic stuff around modifiers and converters
public class AttributeModifierPerk extends AttributeConverterPerk implements AttributeModifierProvider {

    private final Set<PerkAttributeModifier> modifiers = Sets.newHashSet();

    public AttributeModifierPerk(ResourceLocation name, float x, float y) {
        super(name, x, y);
    }

    @Nonnull
    public <V extends AttributeModifierPerk> V addModifier(float modifier, ModifierType mode, PerkAttributeType type) {
        return (V) this.addModifier(type.createModifier(modifier, mode));
    }

    @Nonnull
    public <T extends PerkAttributeModifier, V extends AttributeModifierPerk> V addModifier(T modifier) {
        this.modifiers.add(modifier);
        return (V) this;
    }

    @Override
    public Collection<PerkAttributeModifier> getModifiers(Player player, LogicalSide side, boolean ignoreRequirements) {
        if (!ignoreRequirements && ResearchHelper.getProgress(player, side).getPerkData().isPerkSealed(this)) {
            return Collections.emptyList();
        }

        return new ArrayList<>(this.modifiers);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean addLocalizedTooltip(Collection<MutableComponent> tooltip) {
        Collection<PerkAttributeModifier> modifiers = this.getModifiers(Minecraft.getInstance().player, LogicalSide.CLIENT, true);
        boolean addEmptyLine = !modifiers.isEmpty();

        if (canSeeClient()) {
            for (PerkAttributeModifier modifier : modifiers) {
                String modifierDisplay = modifier.getLocalizedDisplayString();
                if (modifierDisplay != null) {
                    tooltip.add(Component.literal(modifierDisplay));
                } else {
                    addEmptyLine = false;
                }
            }
        }

        return addEmptyLine;
    }

    @Override
    public void deserializeData(JsonObject perkData) {
        super.deserializeData(perkData);

        this.modifiers.clear();

        if (GsonHelper.isValidNode(perkData, "modifiers")) {
            JsonArray array = GsonHelper.getAsJsonArray(perkData, "modifiers");
            for (int i = 0; i < array.size(); i++) {
                JsonObject serializedModifier = GsonHelper.convertToJsonObject(array.get(i), "modifiers[%s]");

                if (serializedModifier.has("custom")) {
                    String customKey = GsonHelper.getAsString(serializedModifier, "custom");
                    PerkAttributeModifier customModifier = RegistriesAS.REGISTRY_PERK_CUSTOM_MODIFIERS.getValue(new ResourceLocation(customKey));
                    if (customModifier == null) {
                        // PORT (1.20.1): skip gated/unregistered custom modifiers rather than hard-failing.
                        AstralSorcery.log.warn("Skipping unregistered custom perk modifier: " + customKey);
                        continue;
                    }
                    this.addModifier(customModifier);
                } else {
                    String typeKey = GsonHelper.getAsString(serializedModifier, "type");
                    PerkAttributeType type = RegistriesAS.REGISTRY_PERK_ATTRIBUTE_TYPES.getValue(new ResourceLocation(typeKey));
                    if (type == null) {
                        // PORT (1.20.1): some attribute types are still gated out of the build (e.g.
                        // miningsize -> removed ToolType API). Skip the modifier with a warning rather than
                        // hard-failing perk-tree load. Re-tighten to a throw once all types are ported.
                        AstralSorcery.log.warn("Skipping perk modifier with unregistered attribute type: " + typeKey);
                        continue;
                    }
                    String modeKey = GsonHelper.getAsString(serializedModifier, "mode");
                    ModifierType mode;
                    try {
                        mode = ModifierType.valueOf(modeKey);
                    } catch (Exception exc) {
                        throw new IllegalArgumentException("Unknown mode: " + modeKey);
                    }
                    float value = GsonHelper.getAsFloat(serializedModifier, "value");

                    this.addModifier(value, mode, type);
                }
            }
        }
    }

    @Override
    public void serializeData(JsonObject perkData) {
        super.serializeData(perkData);

        if (!this.modifiers.isEmpty()) {
            JsonArray array = new JsonArray();
            for (PerkAttributeModifier modifier : this.modifiers) {
                if (modifier instanceof DynamicAttributeModifier) {
                    continue;
                }

                JsonObject serializedModifier = new JsonObject();
                if (modifier.getRegistryName() != null) {
                    serializedModifier.addProperty("custom", modifier.getRegistryName().toString());
                } else {
                    serializedModifier.addProperty("type", modifier.getAttributeType().getRegistryName().toString());
                    serializedModifier.addProperty("mode", modifier.getMode().name());
                    serializedModifier.addProperty("value", modifier.getRawValue());
                }
                array.add(serializedModifier);
            }
            perkData.add("modifiers", array);
        }
    }
}

