/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.render.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import hellfirepvp.astralsorcery.client.registry.RegistryRenderTypes;
import hellfirepvp.astralsorcery.common.util.object.CacheReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: StarryLayerRenderer
 * Created by HellFirePvP
 * Date: 06.01.2021 / 16:00
 */
public class StarryLayerRenderer<E extends LivingEntity, M extends HumanoidModel<E>> extends HumanoidArmorLayer<E, M, HumanoidModel<E>> {

    private static final List<CacheReference<RenderType>> RENDER_TYPES = IntStream.range(0, 2)
            .mapToObj((i) -> new CacheReference<>(() -> RegistryRenderTypes.createDepthProjectionType(i)))
            .collect(Collectors.toList());
    // PORT (1.20.1): PlayerModel takes a baked ModelPart now; createMesh+LayerDefinition.bakeRoot replaces
    // the old new PlayerModel(cubeDeformation, slim) constructor.
    private static final HumanoidModel<?> MODEL_HEAD = bakeModel(-0.5F, false);
    private static final HumanoidModel<?> MODEL_ARMOR = bakeModel(0F, false);
    private static final HumanoidModel<?> MODEL_ARMOR_SMALL = bakeModel(0F, true);

    private static BiPredicate<Player, EquipmentSlot> renderTest = (p, type) -> false;

    private final boolean slimRender;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public StarryLayerRenderer(RenderLayerParent<E, M> entityRendererIn, boolean slimRender) {
        super(entityRendererIn, (HumanoidModel) MODEL_ARMOR, (HumanoidModel) MODEL_ARMOR, Minecraft.getInstance().getModelManager());
        this.slimRender = slimRender;
    }

    private static PlayerModel<?> bakeModel(float cubeDeform, boolean slim) {
        ModelPart root = LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(cubeDeform), slim), 64, 64).bakeRoot();
        return new PlayerModel<>(root, slim);
    }

    public static void addRender(BiPredicate<Player, EquipmentSlot> render) {
        renderTest = renderTest.or(render);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void render(PoseStack renderStack, MultiBufferSource buffer, int light, E entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof Player)) {
            return;
        }

        for (EquipmentSlot slotType : EquipmentSlot.values()) {
            if (slotType.getType() == EquipmentSlot.Type.ARMOR) {
                if (renderTest.test((Player) entity, slotType)) {
                    HumanoidModel model = slotType == EquipmentSlot.HEAD ? (HumanoidModel) MODEL_HEAD : this.slimRender ? (HumanoidModel) MODEL_ARMOR_SMALL : (HumanoidModel) MODEL_ARMOR;
                    this.renderArmorPart(renderStack, buffer, slotType, light, model);
                }
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void renderArmorPart(PoseStack renderStack, MultiBufferSource buffer, EquipmentSlot slotType, int light, HumanoidModel model) {
        this.getParentModel().copyPropertiesTo(model);
        this.setPartVisibility(model, slotType);
        for (CacheReference<RenderType> renderType : RENDER_TYPES) {
            model.renderToBuffer(renderStack, buffer.getBuffer(renderType.get()), light, OverlayTexture.NO_OVERLAY, 0.4F, 0.4F, 1F, 0.1F);
        }
    }
}
