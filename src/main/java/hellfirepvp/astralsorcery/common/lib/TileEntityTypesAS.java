/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.lib;

import hellfirepvp.astralsorcery.common.tile.TileAttunementAltar;
import hellfirepvp.astralsorcery.common.tile.TileInfuser;
import hellfirepvp.astralsorcery.common.tile.TileChalice;
import hellfirepvp.astralsorcery.common.tile.TileFountain;
import hellfirepvp.astralsorcery.common.tile.TileCelestialGateway;
import hellfirepvp.astralsorcery.common.tile.TileCollectorCrystal;
import hellfirepvp.astralsorcery.common.tile.TileGemCrystals;
import hellfirepvp.astralsorcery.common.tile.TileLens;
import hellfirepvp.astralsorcery.common.tile.TileObservatory;
import hellfirepvp.astralsorcery.common.tile.TilePrism;
import hellfirepvp.astralsorcery.common.tile.TileRitualLink;
import hellfirepvp.astralsorcery.common.tile.TileTelescope;
import hellfirepvp.astralsorcery.common.tile.TileTranslucentBlock;
import hellfirepvp.astralsorcery.common.tile.TileWell;
import hellfirepvp.astralsorcery.common.tile.TileIlluminator;
import hellfirepvp.astralsorcery.common.tile.TileRefractionTable;
import hellfirepvp.astralsorcery.common.tile.TileRitualPedestal;
import hellfirepvp.astralsorcery.common.tile.TileTreeBeacon;
import hellfirepvp.astralsorcery.common.tile.TileCelestialCrystals;
import hellfirepvp.astralsorcery.common.tile.TileTreeBeaconComponent;
import hellfirepvp.astralsorcery.common.tile.TileVanishing;
import hellfirepvp.astralsorcery.common.tile.altar.TileAltar;
import hellfirepvp.astralsorcery.common.block.tile.BlockSpectralRelay;
import hellfirepvp.astralsorcery.common.tile.TileSpectralRelay;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TileEntityTypesAS
 * Created by HellFirePvP
 * Date: 01.06.2019 / 13:34
 */
public class TileEntityTypesAS {

    private TileEntityTypesAS() {}

    //PORT: reduced foundation - only ported tiles are exposed here; re-enable each
    //field as its tile lands (and wire it up in RegistryTileEntities once that is ported).
    public static BlockEntityType<TileSpectralRelay> SPECTRAL_RELAY;
    public static BlockEntityType<TileAltar> ALTAR;
    public static BlockEntityType<TileAttunementAltar> ATTUNEMENT_ALTAR;
    public static BlockEntityType<TileCelestialCrystals> CELESTIAL_CRYSTAL_CLUSTER;
    public static BlockEntityType<TileCelestialGateway> GATEWAY;
    public static BlockEntityType<TileChalice> CHALICE;
    public static BlockEntityType<TileCollectorCrystal> COLLECTOR_CRYSTAL;
    public static BlockEntityType<TileFountain> FOUNTAIN;
    public static BlockEntityType<TileGemCrystals> GEM_CRYSTAL_CLUSTER;
    public static BlockEntityType<TileIlluminator> ILLUMINATOR;
    public static BlockEntityType<TileInfuser> INFUSER;
    public static BlockEntityType<TileLens> LENS;
    public static BlockEntityType<TileObservatory> OBSERVATORY;
    public static BlockEntityType<TilePrism> PRISM;
    public static BlockEntityType<TileRefractionTable> REFRACTION_TABLE;
    public static BlockEntityType<TileRitualLink> RITUAL_LINK;
    public static BlockEntityType<TileRitualPedestal> RITUAL_PEDESTAL;
    public static BlockEntityType<TileTelescope> TELESCOPE;
    public static BlockEntityType<TileTranslucentBlock> TRANSLUCENT_BLOCK;
    public static BlockEntityType<TileTreeBeacon> TREE_BEACON;
    public static BlockEntityType<TileTreeBeaconComponent> TREE_BEACON_COMPONENT;
    public static BlockEntityType<TileVanishing> VANISHING;
    public static BlockEntityType<TileWell> WELL;

}
