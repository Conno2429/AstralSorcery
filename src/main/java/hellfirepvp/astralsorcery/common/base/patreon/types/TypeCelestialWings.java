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
import hellfirepvp.astralsorcery.client.ClientScheduler;
import hellfirepvp.astralsorcery.client.effect.function.VFXAlphaFunction;
import hellfirepvp.astralsorcery.client.effect.function.VFXColorFunction;
import hellfirepvp.astralsorcery.client.effect.handler.EffectHelper;
import hellfirepvp.astralsorcery.client.effect.vfx.FXFacingParticle;
import hellfirepvp.astralsorcery.client.lib.EffectTemplatesAS;
import hellfirepvp.astralsorcery.client.lib.RenderTypesAS;
import hellfirepvp.astralsorcery.client.render.ObjModelRender;
import hellfirepvp.astralsorcery.client.util.RenderingVectorUtils;
import hellfirepvp.astralsorcery.common.base.patreon.FlareColor;
import hellfirepvp.astralsorcery.common.base.patreon.PatreonEffect;
import hellfirepvp.astralsorcery.common.util.data.Vector3;
import hellfirepvp.observerlib.common.util.tick.ITickHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.EnumSet;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TypeCelestialWings
 * Created by HellFirePvP
 * Date: 04.04.2020 / 20:56
 */
public class TypeCelestialWings extends PatreonEffect implements ITickHandler {

    private final UUID playerUUID;

    public TypeCelestialWings(UUID effectUUID, @Nullable FlareColor flareColor, UUID playerUUID) {
        super(effectUUID, flareColor);
        this.playerUUID = playerUUID;
    }

    @Override
    public void attachEventListeners(IEventBus bus) {
        super.attachEventListeners(bus);

        bus.register(this);
    }

    @Override
    public void attachTickListeners(Consumer<ITickHandler> registrar) {
        super.attachTickListeners(registrar);

        registrar.accept(this);
    }

    @Override
    public void tick(TickEvent.Type type, Object... context) {
        Player player = (Player) context[0];
        LogicalSide side = (LogicalSide) context[1];

        if (side.isClient() &&
                shouldDoEffect(player) &&
                (Minecraft.getInstance().player != null &&
                        Minecraft.getInstance().player.getUUID().equals(playerUUID) &&
                        !Minecraft.getInstance().options.getCameraType().isFirstPerson())) { //Not-in-first-person
            playEffects(player);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void playEffects(Player player) {
        float rot = RenderingVectorUtils.interpolateRotation(player.yBodyRotO, player.yBodyRot, 0);
        float yOffset = 1.3F;
        if (player.isShiftKeyDown()) {
            yOffset = 1F;
        }
        float f = Math.abs((ClientScheduler.getSystemClientTick() % 240) - 120F) / 120F;
        double offset = Math.cos(f * 2 * Math.PI) * 0.03;

        Vector3 look = new Vector3(1, 0, 0).rotate(Math.toRadians(360F - rot), Vector3.RotAxis.Y_AXIS).normalize();
        Vector3 pos = Vector3.atEntityCorner(player);
        pos.setY(player.getY() + yOffset + offset);

        for (int i = 0; i < 4; i++) {
            double height = -0.1 + Math.min(rand.nextFloat() * 1.3, rand.nextFloat() * 1.3);
            double distance = 1.2F - (rand.nextFloat() * 0.6) * (1 - Math.max(0, height));

            Vector3 dir = look.clone().rotate(Math.toRadians(180 * (rand.nextBoolean() ? 1 : 0)), Vector3.RotAxis.Y_AXIS)
                    .normalize()
                    .multiply(distance);

            Vector3 at = pos.clone().addY(height).add(dir);

            Color col = Color.getHSBColor(0.68F, 1, 0.6F - rand.nextFloat() * 0.5F);

            FXFacingParticle p = EffectHelper.of(EffectTemplatesAS.GENERIC_PARTICLE)
                    .spawn(at)
                    .color(VFXColorFunction.constant(col))
                    .setScaleMultiplier(0.27F + rand.nextFloat() * 0.1F)
                    .alpha(VFXAlphaFunction.FADE_OUT)
                    .setMaxAge(25 + rand.nextInt(20));

            if (rand.nextInt(4) == 0) {
                p.setScaleMultiplier(0.09F + rand.nextFloat() * 0.02F)
                        .color(VFXColorFunction.WHITE)
                        .setMaxAge(10 + rand.nextInt(8));
            } else {
                p.setGravityStrength(0.0003F);
            }
        }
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
        this.renderWings(player, event.getPoseStack(), event.getMultiBufferSource(), event.getPartialTick());
    }

    @OnlyIn(Dist.CLIENT)
    private void renderWings(Player player, PoseStack renderStack, MultiBufferSource buffers, float pTicks) {
        float rot = RenderingVectorUtils.interpolateRotation(player.yBodyRotO, player.yBodyRot, pTicks);
        float yOffset = 1.3F;
        if (player.isShiftKeyDown() && !player.getAbilities().flying) {
            yOffset = 1F;
        }
        float f = Math.abs((ClientScheduler.getSystemClientTick() % 240) - 120F) / 120F;
        double offset = Math.cos(f * 2 * Math.PI) * 0.03;

        //1.20.1: legacy RenderType#setupRenderState/clearRenderState immediate-GL drawing is gone;
        //draw through the player-render MultiBufferSource set up with the wing RenderType instead.
        VertexConsumer buf = buffers.getBuffer(RenderTypesAS.MODEL_CELESTIAL_WINGS);

        renderStack.pushPose();
        renderStack.translate(0, yOffset + offset, 0);
        renderStack.mulPose(Axis.YP.rotationDegrees(180F - rot));
        renderStack.scale(0.02F, 0.02F, 0.02F);

        renderStack.translate(-25, 0, 0);
        ObjModelRender.renderCelestialWings(renderStack, buf);
        renderStack.mulPose(Axis.YP.rotationDegrees(180F));
        renderStack.translate(-50, 0, 0);
        ObjModelRender.renderCelestialWings(renderStack, buf);
        renderStack.popPose();
    }

    @Override
    public EnumSet<TickEvent.Type> getHandledTypes() {
        return EnumSet.of(TickEvent.Type.PLAYER);
    }

    @Override
    public boolean canFire(TickEvent.Phase phase) {
        return phase == TickEvent.Phase.END;
    }

    @Override
    public String getName() {
        return "PatreonEffect - Celestial Wings " + this.playerUUID.toString();
    }
}
