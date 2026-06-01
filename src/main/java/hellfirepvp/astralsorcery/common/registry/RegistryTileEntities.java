/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.tile.TileRitualLink;
import hellfirepvp.astralsorcery.common.tile.TileTelescope;
import hellfirepvp.astralsorcery.common.tile.TileTranslucentBlock;
import hellfirepvp.astralsorcery.common.util.NameUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.TileEntityTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryTileEntities
 * Created by HellFirePvP
 * Date: 01.06.2019 / 13:35
 */
public class RegistryTileEntities {

    private RegistryTileEntities() {}

    // PORT (1.20.1): the legacy TileEntityType.Builder.create(reflective-supplier, blocks) +
    // setRegistryName + RegistryPrimer flow is replaced by RegisterEvent on the vanilla
    // BLOCK_ENTITY_TYPES registry. Builder.create -> BlockEntityType.Builder.of, which takes a
    // (BlockPos, BlockState) BlockEntitySupplier instead of a no-arg reflective newInstance, so each
    // tile is wired via its constructor reference. build(null) is the (no-datafixer) build call.
    private static RegisterEvent.RegisterHelper<BlockEntityType<?>> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryTileEntities::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, helper -> {
            activeHelper = helper;
            try {
                registerTiles();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void registerTiles() {
        RITUAL_LINK = registerTile(TileRitualLink.class, TileRitualLink::new, BlocksAS.RITUAL_LINK);
        // PORT (1.20.1): BlockTelescope / BlockTranslucentBlock are not yet in the build, so these
        // BlockEntityTypes register with no valid blocks for now (nothing places them in-world). Add
        // the block argument once the block ports.
        TELESCOPE = registerTile(TileTelescope.class, TileTelescope::new);
        TRANSLUCENT_BLOCK = registerTile(TileTranslucentBlock.class, TileTranslucentBlock::new);

        // PORT (1.20.1): the tiles below are gated on the starlight-network / recipe / ResearchManager
        // subsystems (their tile classes + blocks are not yet in the build). Uncomment each (+ its
        // TileEntityTypesAS holder field + its block argument) as that tile + block land.
        /*
        SPECTRAL_RELAY = registerTile(TileSpectralRelay.class, TileSpectralRelay::new, BlocksAS.SPECTRAL_RELAY);
        ALTAR = registerTile(TileAltar.class, TileAltar::new, BlocksAS.ALTAR_DISCOVERY, BlocksAS.ALTAR_ATTUNEMENT, BlocksAS.ALTAR_CONSTELLATION, BlocksAS.ALTAR_RADIANCE);
        ATTUNEMENT_ALTAR = registerTile(TileAttunementAltar.class, TileAttunementAltar::new, BlocksAS.ATTUNEMENT_ALTAR);
        CELESTIAL_CRYSTAL_CLUSTER = registerTile(TileCelestialCrystals.class, TileCelestialCrystals::new, BlocksAS.CELESTIAL_CRYSTAL_CLUSTER);
        GATEWAY = registerTile(TileCelestialGateway.class, TileCelestialGateway::new, BlocksAS.GATEWAY);
        CHALICE = registerTile(TileChalice.class, TileChalice::new, BlocksAS.CHALICE);
        COLLECTOR_CRYSTAL = registerTile(TileCollectorCrystal.class, TileCollectorCrystal::new, BlocksAS.ROCK_COLLECTOR_CRYSTAL, BlocksAS.CELESTIAL_COLLECTOR_CRYSTAL);
        FOUNTAIN = registerTile(TileFountain.class, TileFountain::new, BlocksAS.FOUNTAIN);
        GEM_CRYSTAL_CLUSTER = registerTile(TileGemCrystals.class, TileGemCrystals::new, BlocksAS.GEM_CRYSTAL_CLUSTER);
        ILLUMINATOR = registerTile(TileIlluminator.class, TileIlluminator::new, BlocksAS.ILLUMINATOR);
        INFUSER = registerTile(TileInfuser.class, TileInfuser::new, BlocksAS.INFUSER);
        LENS = registerTile(TileLens.class, TileLens::new, BlocksAS.LENS);
        OBSERVATORY = registerTile(TileObservatory.class, TileObservatory::new, BlocksAS.OBSERVATORY);
        PRISM = registerTile(TilePrism.class, TilePrism::new, BlocksAS.PRISM);
        REFRACTION_TABLE = registerTile(TileRefractionTable.class, TileRefractionTable::new, BlocksAS.REFRACTION_TABLE);
        RITUAL_PEDESTAL = registerTile(TileRitualPedestal.class, TileRitualPedestal::new, BlocksAS.RITUAL_PEDESTAL);
        TREE_BEACON = registerTile(TileTreeBeacon.class, TileTreeBeacon::new, BlocksAS.TREE_BEACON);
        TREE_BEACON_COMPONENT = registerTile(TileTreeBeaconComponent.class, TileTreeBeaconComponent::new, BlocksAS.TREE_BEACON_COMPONENT);
        VANISHING = registerTile(TileVanishing.class, TileVanishing::new, BlocksAS.VANISHING);
        WELL = registerTile(TileWell.class, TileWell::new, BlocksAS.WELL);
        */
    }

    // PORT (1.20.1): client renderer binding moved from ClientRegistry.bindTileEntityRenderer to
    // EntityRenderersEvent.RegisterRenderers (client dist), and the RenderX classes are not yet in
    // the build. Re-port under the client subsystem once those land.
    /*
    @OnlyIn(Dist.CLIENT)
    public static void initClient(EntityRenderersEvent.RegisterRenderers event) {
        // event.registerBlockEntityRenderer(ALTAR, RenderAltar::new); ...
    }
    */

    private static <T extends BlockEntity> BlockEntityType<T> registerTile(Class<T> tileClass,
                                                                           BlockEntityType.BlockEntitySupplier<T> supplier,
                                                                           Block... validBlocks) {
        ResourceLocation name = NameUtil.fromClass(tileClass, "Tile");
        BlockEntityType<T> type = BlockEntityType.Builder.of(supplier, validBlocks).build(null);
        activeHelper.register(name, type);
        return type;
    }
}
