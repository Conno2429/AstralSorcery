/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ModelArmorMantle
 * Created by HellFirePvP
 * Date: 17.02.2020 / 21:21
 */
public class ModelArmorMantle extends CustomArmorModel<LivingEntity> {

    //TODO adjust arms at some point

    private final ModelPart bodyReplacement, lArm, rArm, headReplacement;

    public ModelArmorMantle() {
        ModelPart root = createMantleLayer().bakeRoot();
        this.bodyReplacement = root.getChild("bodyReplacement");
        this.headReplacement = root.getChild("headReplacement");
        this.lArm = root.getChild("lArm");
        this.rArm = root.getChild("rArm");
    }

    public static LayerDefinition createMantleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation s = new CubeDeformation(0.01F);

        PartDefinition bodyReplacement = root.addOrReplaceChild("bodyReplacement",
                CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bodyAnchor = bodyReplacement.addOrReplaceChild("bodyAnchor",
                CubeListBuilder.create().texOffs(0, 41).addBox(-1.0F, 0.0F, -1.0F, 2, 2, 2, s),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = bodyAnchor.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -0.5F, -3.0F, 9, 6, 6, s),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("plate",
                CubeListBuilder.create().texOffs(0, 12).addBox(-3.5F, -0.5F, -1.0F, 7, 7, 2, s),
                PartPose.offsetAndRotation(0.0F, 1.0F, -3.0F, 0.08726646259971647F, 0.0F, 0.0F));
        body.addOrReplaceChild("mantle_l",
                CubeListBuilder.create().texOffs(0, 47).mirror().addBox(-8.0F, -3.5F, 1.0F, 9, 21, 5, s),
                PartPose.offsetAndRotation(6.25F, 2.0F, 0.0F, 0.08726646259971647F, 0.2617993877991494F, 0.0F));
        body.addOrReplaceChild("mantle_r",
                CubeListBuilder.create().texOffs(0, 47).addBox(-1.0F, -3.5F, 1.0F, 9, 21, 5, s),
                PartPose.offsetAndRotation(-6.25F, 2.0F, 0.0F, 0.08726646259971647F, -0.2617993877991494F, 0.0F));

        PartDefinition headReplacement = root.addOrReplaceChild("headReplacement",
                CubeListBuilder.create(), PartPose.ZERO);
        headReplacement.addOrReplaceChild("cowl",
                CubeListBuilder.create().texOffs(0, 33).addBox(-4.5F, -4.0F, -4.0F, 9, 5, 9, s),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F));

        PartDefinition lArm = root.addOrReplaceChild("lArm",
                CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition armLAnchor = lArm.addOrReplaceChild("armLAnchor",
                CubeListBuilder.create().texOffs(0, 41).mirror().addBox(-6.0F, -2.0F, -1.0F, 2, 2, 2, s),
                PartPose.offset(4.0F, 2.0F, 0.0F));
        PartDefinition armLpauldron = armLAnchor.addOrReplaceChild("armLpauldron",
                CubeListBuilder.create().texOffs(0, 21).mirror().addBox(-5.45F, -4.0F, -3.0F, 5, 6, 6, s),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armLpauldron.addOrReplaceChild("fitting_l",
                CubeListBuilder.create().texOffs(18, 12).addBox(-6.0F, -2.0F, -1.0F, 4, 1, 2, s),
                PartPose.offsetAndRotation(0.5F, -3.0F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F));

        PartDefinition rArm = root.addOrReplaceChild("rArm",
                CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition armRAnchor = rArm.addOrReplaceChild("armRAnchor",
                CubeListBuilder.create().texOffs(0, 41).mirror().addBox(4.0F, -2.0F, -1.0F, 2, 2, 2, s),
                PartPose.offset(-4.0F, 2.0F, 0.0F));
        PartDefinition armRpauldron = armRAnchor.addOrReplaceChild("armRpauldron",
                CubeListBuilder.create().texOffs(0, 21).addBox(0.45F, -4.0F, -3.0F, 5, 6, 6, s),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armRpauldron.addOrReplaceChild("fitting_r",
                CubeListBuilder.create().texOffs(18, 12).addBox(1.5F, -2.0F, -1.0F, 4, 1, 2, s),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.08726646259971647F));

        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void renderToBuffer(PoseStack matrixStackIn, VertexConsumer bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        // 1.20.1: HumanoidModel head/body/arm parts are final and cannot be reassigned (as the
        // 1.16 original did). Instead copy the animated pose onto the mantle replacement parts
        // and render those directly (legs/hat are simply not drawn).
        this.headReplacement.copyFrom(this.head);
        this.bodyReplacement.copyFrom(this.body);
        this.lArm.copyFrom(this.leftArm);
        this.rArm.copyFrom(this.rightArm);

        this.headReplacement.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        this.bodyReplacement.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        this.lArm.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        this.rArm.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
    }
}
