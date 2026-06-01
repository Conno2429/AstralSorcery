/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.network.play.server;

import net.minecraftforge.fml.LogicalSide;
import hellfirepvp.astralsorcery.common.auxiliary.BlockBreakHelper;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffect;
import hellfirepvp.astralsorcery.common.constellation.effect.aoe.CEffectAevitas;
import hellfirepvp.astralsorcery.common.item.lens.ItemColoredLensFire;
import hellfirepvp.astralsorcery.common.item.wand.ItemWand;
import hellfirepvp.astralsorcery.common.network.base.ASPacket;
import hellfirepvp.astralsorcery.common.starlight.network.handler.BlockTransmutationHandler;
import hellfirepvp.astralsorcery.common.tile.*;
import hellfirepvp.astralsorcery.common.tile.altar.TileAltar;
import hellfirepvp.astralsorcery.common.util.CelestialStrike;
import hellfirepvp.astralsorcery.common.util.data.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: PktPlayEffect
 * Created by HellFirePvP
 * Date: 01.06.2019 / 22:15
 */
public class PktPlayEffect extends ASPacket<PktPlayEffect> {

    private Type type;
    private Consumer<FriendlyByteBuf> encoder = (buf) -> {};

    private FriendlyByteBuf data = null;

    public PktPlayEffect() {}

    public PktPlayEffect(Type type) {
        this.type = type;
    }

    public PktPlayEffect addData(Consumer<FriendlyByteBuf> encoder) {
        this.encoder = this.encoder.andThen(encoder);
        return this;
    }

    public FriendlyByteBuf getExtraData() {
        return data;
    }

    @Nonnull
    @Override
    public Encoder<PktPlayEffect> encoder() {
        return (packet, buffer) -> {
            ByteBufUtils.writeEnumValue(buffer, packet.type);
            packet.encoder.accept(buffer);
        };
    }

    @Nonnull
    @Override
    public Decoder<PktPlayEffect> decoder() {
        return buffer -> {
            Type type = ByteBufUtils.readEnumValue(buffer, Type.class);
            PktPlayEffect pkt = new PktPlayEffect(type);
            ByteBuf buf = Unpooled.buffer(buffer.readableBytes());
            buffer.readBytes(buf);
            pkt.data = new FriendlyByteBuf(buf);
            return pkt;
        };
    }

    @Nonnull
    @Override
    public Handler<PktPlayEffect> handler() {
        return new Handler<PktPlayEffect>() {
            @Override
            @OnlyIn(Dist.CLIENT)
            public void handleClient(PktPlayEffect packet, NetworkEvent.Context context) {
                context.enqueueWork(() -> packet.type.runEffect().accept(packet));
            }

            @Override
            public void handle(PktPlayEffect packet, NetworkEvent.Context context, LogicalSide side) {}
        };
    }

    public static enum Type {

        LIGHTNING,
        BEAM_BREAK,
        BLOCK_EFFECT,
        BLOCK_EFFECT_TUMBLE,
        ROCK_CRYSTAL_COLUMN,
        ROCK_CRYSTAL_SPARKS,
        SMALL_CRYSTAL_BREAK,
        GEM_CRYSTAL_BREAK,
        CROP_GROWTH,
        MELT_BLOCK,
        CELESTIAL_STRIKE,
        ALTAR_RECIPE_FINISH,
        INFUSER_RECIPE_FINISH,
        BLOCK_TRANSMUTATION_TICK,
        TIME_FREEZE_EFFECT,
        LIQUID_FOUNTAIN,
        CONSTELLATION_EFFECT_PING,
        BLOCK_HARVEST_DRAW,
        GATEWAY_REVOKE_EFFECT,
        LIQUID_INTERACTION_LINE,
        FOUNTAIN_TRANSITION_SEGMENT,
        FOUNTAIN_REPLACE_EFFECT,
        ;

        @OnlyIn(Dist.CLIENT)
        private Consumer<PktPlayEffect> runEffect() {
            // PORT: client-side effect dispatch stubbed until the render overhaul + remaining
            // effect tiles (TileInfuser/TileChalice/TileFountain/TileCelestialGateway/MiscPlayEffect/
            // TimeStopEffectHelper) land. Restore the full switch then.
            return (pkt) -> {};
        }

    }

}
