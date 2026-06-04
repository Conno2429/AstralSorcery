/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.lib;

import hellfirepvp.astralsorcery.common.block.base.template.BlockSlabTemplate;
import hellfirepvp.astralsorcery.common.block.base.template.BlockStairsTemplate;
import hellfirepvp.astralsorcery.common.block.blackmarble.*;
import hellfirepvp.astralsorcery.common.block.foliage.BlockGlowFlower;
import hellfirepvp.astralsorcery.common.block.infusedwood.*;
import hellfirepvp.astralsorcery.common.block.marble.*;
import hellfirepvp.astralsorcery.common.block.ore.BlockAquamarineSandOre;
import hellfirepvp.astralsorcery.common.block.ore.BlockRockCrystalOre;
import hellfirepvp.astralsorcery.common.block.ore.BlockStarmetal;
import hellfirepvp.astralsorcery.common.block.ore.BlockStarmetalOre;
import hellfirepvp.astralsorcery.common.block.tile.BlockObservatory;
import hellfirepvp.astralsorcery.common.block.tile.BlockRitualLink;
// PORT (1.20.1): the tile-entity blocks and the liquid-starlight fluid block are gated on the
// BlockEntity/fluid subsystems (not yet in the build). Their imports + holder fields below are
// commented out together; re-enable them as a unit once those subsystems land.
//import hellfirepvp.astralsorcery.common.block.tile.*;
//import hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarAttunement;
//import hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarConstellation;
//import hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarDiscovery;
//import hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarRadiance;
import hellfirepvp.astralsorcery.common.block.tile.crystal.BlockCelestialCollectorCrystal;
import hellfirepvp.astralsorcery.common.block.tile.crystal.BlockRockCollectorCrystal;
//import hellfirepvp.astralsorcery.common.block.tile.fountain.BlockFountainPrime;
//import hellfirepvp.astralsorcery.common.fluid.BlockLiquidStarlight;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BlocksAS
 * Created by HellFirePvP
 * Date: 01.06.2019 / 13:16
 */
public class BlocksAS {

    private BlocksAS() {}

    //public static BlockLiquidStarlight FLUID_LIQUID_STARLIGHT;

    public static BlockMarbleArch          MARBLE_ARCH;
    public static BlockMarbleBricks        MARBLE_BRICKS;
    public static BlockMarbleChiseled      MARBLE_CHISELED;
    public static BlockMarbleEngraved      MARBLE_ENGRAVED;
    public static BlockMarblePillar        MARBLE_PILLAR;
    public static BlockMarbleRaw           MARBLE_RAW;
    public static BlockMarbleRuned         MARBLE_RUNED;
    public static BlockSlabTemplate        MARBLE_SLAB;
    public static BlockStairsTemplate      MARBLE_STAIRS;
    public static BlockBlackMarbleArch     BLACK_MARBLE_ARCH;
    public static BlockBlackMarbleBricks   BLACK_MARBLE_BRICKS;
    public static BlockBlackMarbleChiseled BLACK_MARBLE_CHISELED;
    public static BlockBlackMarbleEngraved BLACK_MARBLE_ENGRAVED;
    public static BlockBlackMarblePillar   BLACK_MARBLE_PILLAR;
    public static BlockBlackMarbleRaw      BLACK_MARBLE_RAW;
    public static BlockBlackMarbleRuned    BLACK_MARBLE_RUNED;
    public static BlockSlabTemplate        BLACK_MARBLE_SLAB;
    public static BlockStairsTemplate      BLACK_MARBLE_STAIRS;
    public static BlockInfusedWood         INFUSED_WOOD;
    public static BlockInfusedWoodArch     INFUSED_WOOD_ARCH;
    public static BlockInfusedWoodColumn   INFUSED_WOOD_COLUMN;
    public static BlockInfusedWoodEngraved INFUSED_WOOD_ENGRAVED;
    public static BlockInfusedWoodEnriched INFUSED_WOOD_ENRICHED;
    public static BlockInfusedWoodInfused  INFUSED_WOOD_INFUSED;
    public static BlockInfusedWoodPlanks   INFUSED_WOOD_PLANKS;
    public static BlockStairsTemplate      INFUSED_WOOD_STAIRS;
    public static BlockSlabTemplate        INFUSED_WOOD_SLAB;

    public static BlockAquamarineSandOre AQUAMARINE_SAND_ORE;
    public static BlockRockCrystalOre    ROCK_CRYSTAL_ORE;
    public static BlockStarmetalOre      STARMETAL_ORE;
    public static BlockStarmetal         STARMETAL;
    public static BlockGlowFlower        GLOW_FLOWER;

    // PORT (1.20.1): first ported tile block — its BlockEntity (TileRitualLink) + BlockEntityType
    // (RegistryTileEntities) are wired. The remaining tile blocks stay reduced below.
    public static BlockRitualLink        RITUAL_LINK;

    // PORT (1.20.1): observatory cluster ported (block+tile+container+helper entity). Holder is
    // live so EntityObservatoryHelper#getPickResult resolves; runtime registration still pending.
    public static BlockObservatory       OBSERVATORY;

    // PORT (1.20.1): hoisted out of the gated block — block classes are in-build; holders stay null
    // until the registration monolith wires them, but render/journal code references them at compile time.
    public static BlockRockCollectorCrystal      ROCK_COLLECTOR_CRYSTAL;
    public static BlockCelestialCollectorCrystal CELESTIAL_COLLECTOR_CRYSTAL;

    // PORT (1.20.1): tile-entity-backed block holders — gated on the BlockEntity subsystem.
    // Re-enable together with the imports above once that subsystem lands.
    /*
    public static BlockAltarDiscovery            ALTAR_DISCOVERY;
    public static BlockAltarAttunement           ALTAR_ATTUNEMENT;
    public static BlockAltarConstellation        ALTAR_CONSTELLATION;
    public static BlockAltarRadiance             ALTAR_RADIANCE;
    public static BlockAttunementAltar           ATTUNEMENT_ALTAR;
    public static BlockCelestialCrystalCluster   CELESTIAL_CRYSTAL_CLUSTER;
    public static BlockLens                      LENS;
    public static BlockPrism                     PRISM;
    public static BlockRitualLink                RITUAL_LINK;
    public static BlockRitualPedestal            RITUAL_PEDESTAL;
    public static BlockInfuser                   INFUSER;
    public static BlockChalice                   CHALICE;
    public static BlockWell                      WELL;
    public static BlockIlluminator               ILLUMINATOR;
    public static BlockTelescope                 TELESCOPE;
    public static BlockRefractionTable           REFRACTION_TABLE;
    public static BlockTreeBeacon                TREE_BEACON;
    public static BlockTreeBeaconComponent       TREE_BEACON_COMPONENT;
    public static BlockCelestialGateway          GATEWAY;
    public static BlockFountain                  FOUNTAIN;
    public static BlockFountainPrime             FOUNTAIN_PRIME_LIQUID;
    public static BlockFountainPrime             FOUNTAIN_PRIME_VORTEX;
    public static BlockFountainPrime             FOUNTAIN_PRIME_ORE;

    public static BlockVanishing                 VANISHING;
    public static BlockStructural                STRUCTURAL;
    */

    // PORT (1.20.1): hoisted out of the gated block — their block classes are in the build cut.
    public static hellfirepvp.astralsorcery.common.block.tile.BlockCelestialGateway  GATEWAY;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockGemCrystalCluster GEM_CRYSTAL_CLUSTER;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockSpectralRelay    SPECTRAL_RELAY;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockFlareLight       FLARE_LIGHT;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockTranslucentBlock TRANSLUCENT_BLOCK;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockLens              LENS;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockPrism            PRISM;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockCelestialCrystalCluster CELESTIAL_CRYSTAL_CLUSTER;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockTelescope             TELESCOPE;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockStructural            STRUCTURAL;
    public static hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarDiscovery    ALTAR_DISCOVERY;
    public static hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarAttunement   ALTAR_ATTUNEMENT;
    public static hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarConstellation ALTAR_CONSTELLATION;
    public static hellfirepvp.astralsorcery.common.block.tile.altar.BlockAltarRadiance     ALTAR_RADIANCE;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockChalice               CHALICE;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockWell                  WELL;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockFountain              FOUNTAIN;
    public static hellfirepvp.astralsorcery.common.block.tile.fountain.BlockFountainPrime FOUNTAIN_PRIME_LIQUID;
    public static hellfirepvp.astralsorcery.common.block.tile.fountain.BlockFountainPrime FOUNTAIN_PRIME_VORTEX;
    public static hellfirepvp.astralsorcery.common.block.tile.fountain.BlockFountainPrime FOUNTAIN_PRIME_ORE;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockInfuser               INFUSER;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockRitualPedestal        RITUAL_PEDESTAL;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockAttunementAltar       ATTUNEMENT_ALTAR;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockIlluminator           ILLUMINATOR;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockRefractionTable       REFRACTION_TABLE;
    public static hellfirepvp.astralsorcery.common.block.tile.BlockTreeBeacon            TREE_BEACON;
    public static hellfirepvp.astralsorcery.common.fluid.BlockLiquidStarlight            FLUID_LIQUID_STARLIGHT;

}
