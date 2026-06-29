/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.lib;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.world.TemplateStructureFeature;
import hellfirepvp.astralsorcery.common.world.feature.ReplaceBlockFeature;
import hellfirepvp.astralsorcery.common.world.feature.RockCrystalFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: WorldGenerationAS
 * Created by HellFirePvP
 * Date: 23.07.2019 / 20:22
 *
 * PORT (1.20.1): worldgen moved from the 1.16 code-driven model (Biome.Category + BiomeLoadingEvent +
 * imperative ConfiguredFeature/Structure construction) to the data-driven datapack registries. This holder
 * now keeps only what code must own: the {@link net.minecraft.world.level.levelgen.feature.Feature} instances,
 * the single generic structure/piece type, and {@link ResourceKey}s pointing at the datapack content
 * (configured/placed features, structures, structure sets) that {@code AstralWorldGenProvider} datagens.
 */
public class WorldGenerationAS {

    private WorldGenerationAS() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> cfKey(String path) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, AstralSorcery.key(path));
    }

    private static ResourceKey<PlacedFeature> pfKey(String path) {
        return ResourceKey.create(Registries.PLACED_FEATURE, AstralSorcery.key(path));
    }

    private static ResourceKey<Structure> structKey(String path) {
        return ResourceKey.create(Registries.STRUCTURE, AstralSorcery.key(path));
    }

    private static ResourceKey<StructureSet> structSetKey(String path) {
        return ResourceKey.create(Registries.STRUCTURE_SET, AstralSorcery.key(path));
    }

    public static class Structures {

        // Template NBT (data/astralsorcery/structures/<path>.nbt) is loaded by these names.
        public static final ResourceLocation KEY_ANCIENT_SHRINE = AstralSorcery.key("ancient_shrine");
        public static final ResourceLocation KEY_DESERT_SHRINE = AstralSorcery.key("desert_shrine");
        public static final ResourceLocation KEY_SMALL_SHRINE = AstralSorcery.key("small_shrine");

        // Datapack structure entries (data/astralsorcery/worldgen/structure/<path>.json)
        public static final ResourceKey<Structure> ANCIENT_SHRINE = structKey("ancient_shrine");
        public static final ResourceKey<Structure> DESERT_SHRINE = structKey("desert_shrine");
        public static final ResourceKey<Structure> SMALL_SHRINE = structKey("small_shrine");

        // Datapack structure sets (data/astralsorcery/worldgen/structure_set/<path>.json)
        public static final ResourceKey<StructureSet> SET_ANCIENT_SHRINE = structSetKey("ancient_shrine");
        public static final ResourceKey<StructureSet> SET_DESERT_SHRINE = structSetKey("desert_shrine");
        public static final ResourceKey<StructureSet> SET_SMALL_SHRINE = structSetKey("small_shrine");

        // Single generic structure + piece type backing all template shrines.
        public static StructureType<TemplateStructureFeature> STRUCTURE_TYPE_TEMPLATE;
        public static StructurePieceType TEMPLATE_PIECE;

    }

    public static class Features {

        // Code-owned Feature types (registered into Registries.FEATURE).
        public static final ResourceLocation KEY_FEATURE_REPLACE_BLOCK = AstralSorcery.key("replace_block");
        public static final ResourceLocation KEY_FEATURE_ROCK_CRYSTAL = AstralSorcery.key("rock_crystal");

        public static final ReplaceBlockFeature REPLACE_BLOCK = new ReplaceBlockFeature();
        public static final RockCrystalFeature ROCK_CRYSTAL = new RockCrystalFeature();

        // Datapack configured features (data/astralsorcery/worldgen/configured_feature/<path>.json)
        public static final ResourceKey<ConfiguredFeature<?, ?>> CF_GLOW_FLOWER = cfKey("glow_flower");
        public static final ResourceKey<ConfiguredFeature<?, ?>> CF_ROCK_CRYSTAL = cfKey("rock_crystal");
        public static final ResourceKey<ConfiguredFeature<?, ?>> CF_AQUAMARINE = cfKey("aquamarine");
        public static final ResourceKey<ConfiguredFeature<?, ?>> CF_MARBLE = cfKey("marble");

        // Datapack placed features (data/astralsorcery/worldgen/placed_feature/<path>.json)
        public static final ResourceKey<PlacedFeature> PF_GLOW_FLOWER = pfKey("glow_flower");
        public static final ResourceKey<PlacedFeature> PF_ROCK_CRYSTAL = pfKey("rock_crystal");
        public static final ResourceKey<PlacedFeature> PF_AQUAMARINE = pfKey("aquamarine");
        public static final ResourceKey<PlacedFeature> PF_MARBLE = pfKey("marble");

    }

    public static class Placements {

        public static final ResourceLocation KEY_PLACEMENT_CHANCE = AstralSorcery.key("chance");
        public static final ResourceLocation KEY_PLACEMENT_RIVERBED = AstralSorcery.key("riverbed");
        public static final ResourceLocation KEY_PLACEMENT_WORLD_FILTER = AstralSorcery.key("world_filter");

    }

    public static class BiomeTags {

        // Biome targeting tags (data/astralsorcery/tags/worldgen/biome/<path>.json), populated by datagen.
        public static final TagKey<Biome> HAS_ANCIENT_SHRINE = tag("has_structure/ancient_shrine");
        public static final TagKey<Biome> HAS_DESERT_SHRINE = tag("has_structure/desert_shrine");
        public static final TagKey<Biome> HAS_SMALL_SHRINE = tag("has_structure/small_shrine");
        public static final TagKey<Biome> HAS_GLOW_FLOWER = tag("has_feature/glow_flower");

        private static TagKey<Biome> tag(String path) {
            return TagKey.create(Registries.BIOME, AstralSorcery.key(path));
        }
    }
}
