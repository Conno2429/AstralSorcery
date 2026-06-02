/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.network.play.client;

import hellfirepvp.astralsorcery.common.constellation.ConstellationRegistry;
import hellfirepvp.astralsorcery.common.constellation.DrawnConstellation;
import hellfirepvp.astralsorcery.common.network.base.ASPacket;
import hellfirepvp.astralsorcery.common.tile.TileRefractionTable;
import hellfirepvp.astralsorcery.common.util.MiscUtils;
import hellfirepvp.astralsorcery.common.util.data.ByteBufUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.annotation.Nonnull;
import java.awt.*;
import java.util.LinkedList;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: PktEngraveGlass
 * Created by HellFirePvP
 * Date: 02.06.2019 / 13:48
 */
public class PktEngraveGlass extends ASPacket<PktEngraveGlass> {

    private ResourceKey<Level> dim;
    private BlockPos pos;
    private List<DrawnConstellation> constellations = new LinkedList<>();

    public PktEngraveGlass() {}

    public PktEngraveGlass(ResourceKey<Level> dim, BlockPos pos, List<DrawnConstellation> constellations) {
        this.dim = dim;
        this.pos = pos;
        this.constellations = constellations;
    }
    @Nonnull
    @Override
    public Encoder<PktEngraveGlass> encoder() {
        return (packet, buffer) -> {
            // PORT (1.20.1): write/readVanillaRegistryEntry + write/readRegistryEntry dropped —
            // sync the dimension + constellation by ResourceLocation (per PktDiscoverConstellation).
            ByteBufUtils.writeResourceLocation(buffer, packet.dim.location());
            ByteBufUtils.writePos(buffer, packet.pos);
            ByteBufUtils.writeCollection(buffer, packet.constellations, (buf, cst) -> {
                buf.writeInt(cst.getPoint().x);
                buf.writeInt(cst.getPoint().y);
                ByteBufUtils.writeResourceLocation(buf, cst.getConstellation().getRegistryName());
            });
        };
    }

    @Nonnull
    @Override
    public Decoder<PktEngraveGlass> decoder() {
        return buffer -> {
            PktEngraveGlass pkt = new PktEngraveGlass();

            pkt.dim = ResourceKey.create(Registries.DIMENSION, ByteBufUtils.readResourceLocation(buffer));
            pkt.pos = ByteBufUtils.readPos(buffer);
            pkt.constellations = ByteBufUtils.readList(buffer, buf ->
                    new DrawnConstellation(
                            new Point(buf.readInt(), buf.readInt()),
                            ConstellationRegistry.getConstellation(ByteBufUtils.readResourceLocation(buf))));

            return pkt;
        };
    }

    @Nonnull
    @Override
    public Handler<PktEngraveGlass> handler() {
        return (packet, context, side) -> {
            context.enqueueWork(() -> {
                //TODO 1.16.2 re-check once worlds are not all constantly loaded
                // PORT (1.20.1): LogicalSidedProvider.INSTANCE removed; use ServerLifecycleHooks.
                MinecraftServer srv = ServerLifecycleHooks.getCurrentServer();
                ServerLevel world = srv == null ? null : srv.getLevel(packet.dim);
                TileRefractionTable tmt = MiscUtils.getTileAt(world, packet.pos, TileRefractionTable.class, false);
                if (tmt != null && !packet.constellations.isEmpty()) {
                    List<DrawnConstellation> cstList = packet.constellations.subList(0, Math.min(3, packet.constellations.size()));
                    tmt.engraveGlass(cstList);
                }
            });
        };
    }
}
