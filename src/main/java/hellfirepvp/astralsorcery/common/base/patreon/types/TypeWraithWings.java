/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.base.patreon.types;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import hellfirepvp.astralsorcery.client.lib.RenderTypesAS;
import hellfirepvp.astralsorcery.client.render.ObjModelRender;
import hellfirepvp.astralsorcery.client.util.RenderingVectorUtils;
import hellfirepvp.astralsorcery.common.base.patreon.FlareColor;
import hellfirepvp.astralsorcery.common.base.patreon.PatreonEffect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TypeWraithWings
 * Created by HellFirePvP
 * Date: 04.03.2020 / 23:06
 */
public class TypeWraithWings extends PatreonEffect {

    private final UUID playerUUID;

    public TypeWraithWings(UUID effectUUID, @Nullable FlareColor flareColor, UUID playerUUID) {
        super(effectUUID, flareColor);
        this.playerUUID = playerUUID;
    }

    @Override
    public void attachEventListeners(IEventBus bus) {
        super.attachEventListeners(bus);

        bus.register(this);
    }

    private boolean shouldDoEffect(Player player) {
        return player.getUUID().equals(playerUUID) &&
                !player.isPassenger() &&
                !player.isFallFlying() &&
                !player.hasEffect(MobEffects.INVISIBILITY);
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    void onRender(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (!shouldDoEffect(player)) {
            return;
        }
        PoseStack renderStack = event.getPoseStack();
        //1.20.1: legacy RenderType#setupRenderState/clearRenderState immediate-GL drawing is gone;
        //draw through the player-render MultiBufferSource set up with the wing RenderType instead.
        VertexConsumer buf = event.getMultiBufferSource().getBuffer(RenderTypesAS.MODEL_WRAITH_WINGS);

        float rot = RenderingVectorUtils.interpolateRotation(player.yBodyRotO, player.yBodyRot, event.getPartialTick());

        float yOffset = 1.2F;
        if (player.isShiftKeyDown() && !player.getAbilities().flying) {
            yOffset = 1F;
        }

        renderStack.pushPose();

        float swimAngle = player.getSwimAmount(event.getPartialTick());
        if (swimAngle > 0) {
            float waterPitch = player.isInWater() ? -90.0F - player.getXRot() : -90.0F;
            float bodySwimAngle = Mth.lerp(swimAngle, 0.0F, waterPitch);
            renderStack.mulPose(Axis.YP.rotationDegrees(180 - rot));
            renderStack.mulPose(Axis.XP.rotationDegrees(bodySwimAngle));
            if (player.isVisuallySwimming()) {
                renderStack.translate(0, -1, 0.3);
            }
        } else {
            renderStack.mulPose(Axis.YP.rotationDegrees(180 - rot));
        }

        renderStack.translate(0, yOffset, 0);
        renderStack.scale(0.32F, 0.32F, 0.32F);

        renderStack.pushPose();
        renderStack.translate(-2.3, 0, 0.8);
        renderStack.mulPose(Axis.YP.rotationDegrees(10));
        ObjModelRender.renderWraithWings(renderStack, buf);
        renderStack.popPose();

        renderStack.pushPose();
        renderStack.mulPose(Axis.YP.rotationDegrees(180));
        renderStack.translate(-2.3, 0, -0.8);
        renderStack.mulPose(Axis.YN.rotationDegrees(10));
        ObjModelRender.renderWraithWings(renderStack, buf);
        renderStack.popPose();

        renderStack.popPose();
    }
}
