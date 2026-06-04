/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.datagen.data.advancements;

import com.google.common.collect.Sets;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.advancement.AttuneCrystalTrigger;
import hellfirepvp.astralsorcery.common.advancement.AttuneSelfTrigger;
import hellfirepvp.astralsorcery.common.advancement.DiscoverConstellationTrigger;
import hellfirepvp.astralsorcery.common.advancement.instance.AltarRecipeInstance;
import hellfirepvp.astralsorcery.common.advancement.instance.ConstellationInstance;
import hellfirepvp.astralsorcery.common.advancement.instance.PerkLevelInstance;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AstralAdvancementProvider
 * Created by HellFirePvP
 * Date: 11.05.2020 / 20:11
 */
public class AstralAdvancementProvider implements DataProvider {

    private final PackOutput.PathProvider pathProvider;

    public AstralAdvancementProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancements");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Set<ResourceLocation> set = Sets.newHashSet();
        List<CompletableFuture<?>> futures = new ArrayList<>();
        Consumer<Advancement> registrar = (advancement) -> {
            if (!set.add(advancement.getId())) {
                throw new IllegalStateException("Duplicate advancement " + advancement.getId());
            }
            Path outPath = this.pathProvider.json(advancement.getId());
            futures.add(DataProvider.saveStable(cache, advancement.deconstruct().serializeToJson(), outPath));
        };

        this.registerAdvancements(registrar);
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    @Override
    public String getName() {
        return "Advancements";
    }

    private Component title(String key) {
        return Component.translatable(String.format("advancements.astralsorcery.%s.title", key));
    }

    private Component description(String key) {
        return Component.translatable(String.format("advancements.astralsorcery.%s.desc", key));
    }

    private void registerAdvancements(Consumer<Advancement> registrar) {
        Advancement root = Advancement.Builder.advancement()
                .display(ItemsAS.TOME, title("root"), description("root"),
                        AstralSorcery.key("textures/block/black_marble_raw.png"),
                        FrameType.TASK, false, false, false)
                .addCriterion("astralsorcery_present", PlayerTrigger.TriggerInstance.tick())
                .save(registrar, AstralSorcery.key("root").toString());

        Advancement foundRockCrystals = Advancement.Builder.advancement()
                .parent(root)
                .display(ItemsAS.ROCK_CRYSTAL, title("rock_crystals"), description("rock_crystals"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("rock_crystal_in_inventory", InventoryChangeTrigger.TriggerInstance.hasItems(ItemsAS.ROCK_CRYSTAL))
                .save(registrar, AstralSorcery.key("rock_crystals").toString());
        Advancement foundCelestialCrystals = Advancement.Builder.advancement()
                .parent(foundRockCrystals)
                .display(ItemsAS.CELESTIAL_CRYSTAL, title("celestial_crystals"), description("celestial_crystals"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("celestial_crystal_in_inventory", InventoryChangeTrigger.TriggerInstance.hasItems(ItemsAS.CELESTIAL_CRYSTAL))
                .save(registrar, AstralSorcery.key("celestial_crystals").toString());

        Advancement craftAltarT2 = Advancement.Builder.advancement()
                .parent(foundRockCrystals)
                .display(BlocksAS.ALTAR_ATTUNEMENT, title("craft_t2_altar"), description("craft_t2_altar"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("altar_craft_t2_altar", AltarRecipeInstance.withOutput(BlocksAS.ALTAR_ATTUNEMENT))
                .save(registrar, AstralSorcery.key("craft_t2_altar").toString());
        Advancement craftAltarT3 = Advancement.Builder.advancement()
                .parent(craftAltarT2)
                .display(BlocksAS.ALTAR_CONSTELLATION, title("craft_t3_altar"), description("craft_t3_altar"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("altar_craft_t3_altar", AltarRecipeInstance.withOutput(BlocksAS.ALTAR_CONSTELLATION))
                .save(registrar, AstralSorcery.key("craft_t3_altar").toString());
        Advancement craftAltarT4 = Advancement.Builder.advancement()
                .parent(craftAltarT3)
                .display(BlocksAS.ALTAR_CONSTELLATION, title("craft_t4_altar"), description("craft_t4_altar"),
                        null, FrameType.CHALLENGE, true, true, false)
                .addCriterion("altar_craft_t3_altar", AltarRecipeInstance.withOutput(BlocksAS.ALTAR_RADIANCE))
                .save(registrar, AstralSorcery.key("craft_t4_altar").toString());

        Advancement findAnyConstellation = Advancement.Builder.advancement()
                .parent(root)
                .display(BlocksAS.TELESCOPE, title("find_constellation"), description("find_constellation"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("any_constellation_discovered", ConstellationInstance.any(DiscoverConstellationTrigger.ID))
                .save(registrar, AstralSorcery.key("find_constellation").toString());
        Advancement findWeakConstellation = Advancement.Builder.advancement()
                .parent(findAnyConstellation)
                .display(BlocksAS.TELESCOPE, title("find_weak_constellation"), description("find_weak_constellation"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("weak_constellation_discovered", ConstellationInstance.anyWeak(DiscoverConstellationTrigger.ID))
                .save(registrar, AstralSorcery.key("find_weak_constellation").toString());
        Advancement findMinorConstellation = Advancement.Builder.advancement()
                .parent(findWeakConstellation)
                .display(BlocksAS.OBSERVATORY, title("find_minor_constellation"), description("find_minor_constellation"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("minor_constellation_discovered", ConstellationInstance.anyMinor(DiscoverConstellationTrigger.ID))
                .save(registrar, AstralSorcery.key("find_minor_constellation").toString());

        Advancement attuneSelf = Advancement.Builder.advancement()
                .parent(findAnyConstellation)
                .display(BlocksAS.ATTUNEMENT_ALTAR, title("attune_self"), description("attune_self"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("attune_self", ConstellationInstance.any(AttuneSelfTrigger.ID))
                .save(registrar, AstralSorcery.key("attune_self").toString());
        Advancement attuneCrystal = Advancement.Builder.advancement()
                .parent(attuneSelf)
                .display(BlocksAS.RITUAL_PEDESTAL, title("attune_crystal"), description("attune_crystal"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("attune_crystal", ConstellationInstance.anyWeak(AttuneCrystalTrigger.ID))
                .save(registrar, AstralSorcery.key("attune_crystal").toString());
        Advancement attuneCrystalTrait = Advancement.Builder.advancement()
                .parent(attuneCrystal)
                .display(BlocksAS.RITUAL_PEDESTAL, title("attune_trait"), description("attune_trait"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("attune_trait", ConstellationInstance.anyMinor(AttuneCrystalTrigger.ID))
                .save(registrar, AstralSorcery.key("attune_trait").toString());

        Advancement perkLevelSmall = Advancement.Builder.advancement()
                .parent(attuneSelf)
                .display(BlocksAS.SPECTRAL_RELAY, title("perk_level_small"), description("perk_level_small"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("gain_perk_level_small", PerkLevelInstance.reachLevel(10))
                .save(registrar, AstralSorcery.key("perk_level_small").toString());
        Advancement perkLevelMedium = Advancement.Builder.advancement()
                .parent(perkLevelSmall)
                .display(BlocksAS.SPECTRAL_RELAY, title("perk_level_medium"), description("perk_level_medium"),
                        null, FrameType.TASK, true, true, false)
                .addCriterion("gain_perk_level_medium", PerkLevelInstance.reachLevel(25))
                .save(registrar, AstralSorcery.key("perk_level_medium").toString());
        Advancement perkLevelLarge = Advancement.Builder.advancement()
                .parent(perkLevelMedium)
                .display(BlocksAS.SPECTRAL_RELAY, title("perk_level_large"), description("perk_level_large"),
                        null, FrameType.CHALLENGE, true, true, false)
                .addCriterion("gain_perk_level_large", PerkLevelInstance.reachLevel(40))
                .save(registrar, AstralSorcery.key("perk_level_large").toString());
    }
}
