/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.datagen.data.worldgen;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.WorldGenerationAS;
import hellfirepvp.astralsorcery.common.world.TemplateStructureFeature;
import hellfirepvp.astralsorcery.common.world.feature.config.ReplaceBlockConfig;
import hellfirepvp.astralsorcery.common.world.placement.ChancePlacement;
import hellfirepvp.astralsorcery.common.world.placement.RiverbedPlacement;
import hellfirepvp.astralsorcery.common.world.placement.WorldFilteredPlacement;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.Set;

import net.minecraft.core.HolderLookup;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AstralWorldGenProvider
 *
 * PORT (1.20.1): generates the data-driven worldgen content that replaced the 1.16 code path —
 * configured features, placed features, structures, structure sets and the Forge biome modifiers that
 * inject the placed features into biomes. The custom AS feature/placement/structure *types* are still
 * code-registered (see RegistryWorldGeneration); this only emits the JSON instances that reference them.
 */
public class AstralWorldGenProvider extends DatapackBuiltinEntriesProvider {

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, AstralWorldGenProvider::bootstrapConfiguredFeatures)
            .add(Registries.PLACED_FEATURE, AstralWorldGenProvider::bootstrapPlacedFeatures)
            .add(Registries.STRUCTURE, AstralWorldGenProvider::bootstrapStructures)
            .add(Registries.STRUCTURE_SET, AstralWorldGenProvider::bootstrapStructureSets)
            .add(ForgeRegistries.Keys.BIOME_MODIFIERS, AstralWorldGenProvider::bootstrapBiomeModifiers);

    public AstralWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, BUILDER, Set.of(AstralSorcery.MODID));
    }

    private static WorldFilteredPlacement overworldFilter() {
        return WorldFilteredPlacement.inWorlds(false, List.of(Level.OVERWORLD));
    }

    // ------------------------------------------------------------------------------------------------
    // Configured features
    // ------------------------------------------------------------------------------------------------

    private static void bootstrapConfiguredFeatures(BootstapContext<ConfiguredFeature<?, ?>> ctx) {
        ctx.register(WorldGenerationAS.Features.CF_GLOW_FLOWER, new ConfiguredFeature<>(
                Feature.FLOWER,
                FeatureUtils.simpleRandomPatchConfiguration(12, PlacementUtils.onlyWhenEmpty(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(BlocksAS.GLOW_FLOWER.defaultBlockState()))))));

        ctx.register(WorldGenerationAS.Features.CF_ROCK_CRYSTAL, new ConfiguredFeature<>(
                WorldGenerationAS.Features.ROCK_CRYSTAL,
                new ReplaceBlockConfig(new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                        BlocksAS.ROCK_CRYSTAL_ORE.defaultBlockState())));

        ctx.register(WorldGenerationAS.Features.CF_AQUAMARINE, new ConfiguredFeature<>(
                WorldGenerationAS.Features.REPLACE_BLOCK,
                new ReplaceBlockConfig(new TagMatchTest(BlockTags.SAND),
                        BlocksAS.AQUAMARINE_SAND_ORE.defaultBlockState())));

        ctx.register(WorldGenerationAS.Features.CF_MARBLE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD),
                        BlocksAS.MARBLE_RAW.defaultBlockState(), 26)));
    }

    // ------------------------------------------------------------------------------------------------
    // Placed features
    // ------------------------------------------------------------------------------------------------

    private static void bootstrapPlacedFeatures(BootstapContext<PlacedFeature> ctx) {
        HolderGetter<ConfiguredFeature<?, ?>> cf = ctx.lookup(Registries.CONFIGURED_FEATURE);

        ctx.register(WorldGenerationAS.Features.PF_GLOW_FLOWER, new PlacedFeature(
                cf.getOrThrow(WorldGenerationAS.Features.CF_GLOW_FLOWER),
                List.<PlacementModifier>of(
                        CountPlacement.of(6),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP,
                        overworldFilter(),
                        BiomeFilter.biome())));

        ctx.register(WorldGenerationAS.Features.PF_ROCK_CRYSTAL, new PlacedFeature(
                cf.getOrThrow(WorldGenerationAS.Features.CF_ROCK_CRYSTAL),
                List.<PlacementModifier>of(
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(0), VerticalAnchor.absolute(40)),
                        ChancePlacement.withChance(1F / 25F),
                        overworldFilter(),
                        BiomeFilter.biome())));

        ctx.register(WorldGenerationAS.Features.PF_AQUAMARINE, new PlacedFeature(
                cf.getOrThrow(WorldGenerationAS.Features.CF_AQUAMARINE),
                List.<PlacementModifier>of(
                        CountPlacement.of(8),
                        RiverbedPlacement.INSTANCE,
                        overworldFilter(),
                        BiomeFilter.biome())));

        ctx.register(WorldGenerationAS.Features.PF_MARBLE, new PlacedFeature(
                cf.getOrThrow(WorldGenerationAS.Features.CF_MARBLE),
                List.<PlacementModifier>of(
                        CountPlacement.of(10),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(0), VerticalAnchor.absolute(96)),
                        WorldFilteredPlacement.inWorlds(true, List.of()),
                        BiomeFilter.biome())));
    }

    // ------------------------------------------------------------------------------------------------
    // Structures
    // ------------------------------------------------------------------------------------------------

    private static Structure.StructureSettings settings(HolderSet<Biome> biomes) {
        return new Structure.StructureSettings(biomes, Map.of(),
                GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.NONE);
    }

    private static void bootstrapStructures(BootstapContext<Structure> ctx) {
        HolderGetter<Biome> biomes = ctx.lookup(Registries.BIOME);

        ctx.register(WorldGenerationAS.Structures.ANCIENT_SHRINE, new TemplateStructureFeature(
                settings(biomes.getOrThrow(WorldGenerationAS.BiomeTags.HAS_ANCIENT_SHRINE)),
                WorldGenerationAS.Structures.KEY_ANCIENT_SHRINE, -7));

        ctx.register(WorldGenerationAS.Structures.DESERT_SHRINE, new TemplateStructureFeature(
                settings(biomes.getOrThrow(WorldGenerationAS.BiomeTags.HAS_DESERT_SHRINE)),
                WorldGenerationAS.Structures.KEY_DESERT_SHRINE, -11));

        ctx.register(WorldGenerationAS.Structures.SMALL_SHRINE, new TemplateStructureFeature(
                settings(biomes.getOrThrow(WorldGenerationAS.BiomeTags.HAS_SMALL_SHRINE)),
                WorldGenerationAS.Structures.KEY_SMALL_SHRINE, 0));
    }

    // ------------------------------------------------------------------------------------------------
    // Structure sets (spacing / separation)
    // ------------------------------------------------------------------------------------------------

    private static void bootstrapStructureSets(BootstapContext<StructureSet> ctx) {
        HolderGetter<Structure> structures = ctx.lookup(Registries.STRUCTURE);

        ctx.register(WorldGenerationAS.Structures.SET_ANCIENT_SHRINE, new StructureSet(
                structures.getOrThrow(WorldGenerationAS.Structures.ANCIENT_SHRINE),
                new RandomSpreadStructurePlacement(18, 4, RandomSpreadType.LINEAR, 165748121)));

        ctx.register(WorldGenerationAS.Structures.SET_DESERT_SHRINE, new StructureSet(
                structures.getOrThrow(WorldGenerationAS.Structures.DESERT_SHRINE),
                new RandomSpreadStructurePlacement(18, 4, RandomSpreadType.LINEAR, 165748122)));

        ctx.register(WorldGenerationAS.Structures.SET_SMALL_SHRINE, new StructureSet(
                structures.getOrThrow(WorldGenerationAS.Structures.SMALL_SHRINE),
                new RandomSpreadStructurePlacement(18, 4, RandomSpreadType.LINEAR, 165748123)));
    }

    // ------------------------------------------------------------------------------------------------
    // Biome modifiers (inject placed features into biomes)
    // ------------------------------------------------------------------------------------------------

    private static void bootstrapBiomeModifiers(BootstapContext<BiomeModifier> ctx) {
        HolderGetter<Biome> biomes = ctx.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = ctx.lookup(Registries.PLACED_FEATURE);

        ctx.register(modifierKey("add_glow_flower"), new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(WorldGenerationAS.BiomeTags.HAS_GLOW_FLOWER),
                HolderSet.direct(features.getOrThrow(WorldGenerationAS.Features.PF_GLOW_FLOWER)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        ctx.register(modifierKey("add_rock_crystal"), new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(features.getOrThrow(WorldGenerationAS.Features.PF_ROCK_CRYSTAL)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        ctx.register(modifierKey("add_aquamarine"), new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(features.getOrThrow(WorldGenerationAS.Features.PF_AQUAMARINE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        ctx.register(modifierKey("add_marble"), new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(features.getOrThrow(WorldGenerationAS.Features.PF_MARBLE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static net.minecraft.resources.ResourceKey<BiomeModifier> modifierKey(String path) {
        return net.minecraft.resources.ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, AstralSorcery.key(path));
    }
}
