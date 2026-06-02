/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.network.play.client;

import hellfirepvp.astralsorcery.client.screen.ScreenTelescope;
import hellfirepvp.astralsorcery.common.network.base.ASPacket;
import hellfirepvp.astralsorcery.common.tile.TileTelescope;
import hellfirepvp.astralsorcery.common.util.MiscUtils;
import hellfirepvp.astralsorcery.common.util.data.ByteBufUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.annotation.Nonnull;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: PktRotateTelescope
 * Created by HellFirePvP
 * Date: 02.06.2019 / 14:58
 */
public class PktRotateTelescope extends ASPacket<PktRotateTelescope> {

    private boolean isClockwise = false;
    private ResourceKey<Level> dim = null;
    private BlockPos pos = BlockPos.ZERO;

    public PktRotateTelescope() {}

    public PktRotateTelescope(boolean isClockwise, ResourceKey<Level> dim, BlockPos pos) {
        this.isClockwise = isClockwise;
        this.dim = dim;
        this.pos = pos;
    }
    @Nonnull
    @Override
    public Encoder<PktRotateTelescope> encoder() {
        return (packet, buffer) -> {
            buffer.writeBoolean(packet.isClockwise);
            // PORT (1.20.1): write/readVanillaRegistryEntry dropped — sync the dimension by its
            // ResourceLocation and rebuild the ResourceKey on read (per PktRequestSeed).
            ByteBufUtils.writeOptional(buffer, packet.dim, (buf, key) -> ByteBufUtils.writeResourceLocation(buf, key.location()));
            ByteBufUtils.writePos(buffer, packet.pos);
        };
    }

    @Nonnull
    @Override
    public Decoder<PktRotateTelescope> decoder() {
        return buffer -> {
            PktRotateTelescope pkt = new PktRotateTelescope();

            pkt.isClockwise = buffer.readBoolean();
            pkt.dim = ByteBufUtils.readOptional(buffer, buf -> ResourceKey.create(Registries.DIMENSION, ByteBufUtils.readResourceLocation(buf)));
            pkt.pos = ByteBufUtils.readPos(buffer);

            return pkt;
        };
    }

    @Nonnull
    @Override
    public Handler<PktRotateTelescope> handler() {
        return new Handler<PktRotateTelescope>() {
            @Override
            @OnlyIn(Dist.CLIENT)
            public void handleClient(PktRotateTelescope packet, NetworkEvent.Context context) {
                context.enqueueWork(() -> {
                    // PORT (1.20.1): LogicalSidedProvider.CLIENTWORLD removed; use Minecraft#level.
                    Level world = Minecraft.getInstance().level;
                    if (world != null) {
                        TileTelescope tt = MiscUtils.getTileAt(world, packet.pos, TileTelescope.class, false);
                        if(tt != null) {
                            tt.setRotation(packet.isClockwise ? tt.getRotation().nextClockWise() : tt.getRotation().nextCounterClockWise());
                        }
                    }
                    if (Minecraft.getInstance().screen instanceof ScreenTelescope) {
                        ((ScreenTelescope) Minecraft.getInstance().screen).handleRotationChange(packet.isClockwise);
                    }
                });
            }

            @Override
            public void handle(PktRotateTelescope packet, NetworkEvent.Context context, LogicalSide side) {
                context.enqueueWork(() -> {
                    //TODO 1.16.2 re-check once worlds are not all constantly loaded
                    // PORT (1.20.1): LogicalSidedProvider.INSTANCE removed; use ServerLifecycleHooks.
                    MinecraftServer srv = ServerLifecycleHooks.getCurrentServer();
                    ServerLevel world = srv == null ? null : srv.getLevel(packet.dim);

                    TileTelescope tt = MiscUtils.getTileAt(world, packet.pos, TileTelescope.class, false);
                    if(tt != null) {
                        tt.setRotation(packet.isClockwise ? tt.getRotation().nextClockWise() : tt.getRotation().nextCounterClockWise());
                        packet.replyWith(new PktRotateTelescope(packet.isClockwise, packet.dim, packet.pos), context);
                    }
                });
            }
        };
    }
}
