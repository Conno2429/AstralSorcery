/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import hellfirepvp.astralsorcery.client.ClientScheduler;
import hellfirepvp.astralsorcery.client.data.config.entry.RenderingConfig;
import hellfirepvp.astralsorcery.client.effect.EntityComplexFX;
import hellfirepvp.astralsorcery.common.util.data.Vector3;
import hellfirepvp.observerlib.client.util.BufferDecoratorBuilder;
import hellfirepvp.observerlib.client.util.RenderTypeDecorator;
import hellfirepvp.observerlib.common.util.RegistryUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.fluids.FluidStack;
import org.apache.commons.lang3.ObjectUtils;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RenderingUtils
 * Created by HellFirePvP
 * Date: 27.05.2019 / 22:26
 *
 * 1.20.1 port note: the immediate-mode draw primitives + color helpers (bottom
 * layer) plus the item/block-model/in-world-text render half are ported here.
 * 1.20.1 render API map: IBakedModel->BakedModel, model.isBuiltInRenderer()->
 * isCustomRenderer(), ItemCameraTransforms.TransformType->ItemDisplayContext,
 * ForgeHooksClient.handleCameraTransforms(stack,model,type,bool)->
 * model.applyTransform(ItemDisplayContext,PoseStack,bool), model.isLayered()/
 * getLayerModels()->model.getRenderPasses(stack,fabulous)+layer.getRenderTypes(
 * stack,fabulous), RenderTypeLookup.func_239219_a_->per-pass getRenderTypes,
 * ItemRenderer.getEntityGlintVertexBuilder->getFoilBuffer, getDirectGlint->
 * getCompassFoilBuffer, stack.hasEffect()->hasFoil(), getItemModelWithOverrides
 * ->getModel(stack,level,entity,seed), vb.addVertexData->putBulkData,
 * IModelData/EmptyModelData->ModelData/ModelData.EMPTY, RenderHelper.setupGui*
 * DiffuseLighting->Lighting.setupForFlatItems()/setupFor3DItems(),
 * TextureManager.bindTexture->RenderSystem.setShaderTexture, AtlasTexture.
 * LOCATION_BLOCKS_TEXTURE->TextureAtlas.LOCATION_BLOCKS, getRenderTypeBuffers()
 * .getBufferSource()->renderBuffers().bufferSource(), BlockRendererDispatcher->
 * BlockRenderDispatcher (getBlockRenderer()), renderModel->renderBatched,
 * getBlockModelRenderer().renderModel->getModelRenderer().tesselateBlock,
 * getModelForState->getBlockModel, state.getRenderType()->getRenderShape(),
 * BlockRenderType->RenderShape, item bar: showDurabilityBar->isBarVisible,
 * getDurabilityForDisplay/getRGBDurabilityForDisplay->getBarWidth()/getBarColor(),
 * player.getCooldownTracker().getCooldown->getCooldowns().getCooldownPercent.
 * The REMOVED RenderSystem.enable/disableAlphaTest/RescaleNormal/color4f/
 * disableLighting/disableTexture calls are dropped (shader-driven now).
 * getParticleTexture(FluidStack) is restored (1.20.1: fluid still-texture via
 * IClientFluidTypeExtensions.of(fluid).getStillTexture(stack) -> block-atlas sprite).
 * renderItemAsEntity is restored (1.20.1: ItemEntity#age is PUBLIC — no AT needed;
 * EntityRenderDispatcher#render applies the (x,y,z) offset).
 * getParticleTexture(ItemStack/BlockState) restored (1.20.1: ItemModelMesher->
 * ItemModelShaper, mdl.getParticleTexture(EmptyModelData)->getParticleIcon(ModelData.EMPTY),
 * getBlockRendererDispatcher().getBlockModelShapes()->getBlockRenderer().getBlockModelShaper(),
 * state.isAir(world,pos)->isAir()). playBlockBreakParticles restored (1.20.1:
 * ClientWorld->ClientLevel, ParticleManager->ParticleEngine, VoxelShapes.fullCube()->
 * Shapes.block(), VoxelShape.forEachBox->forAllBoxes, DiggingParticle->TerrainParticle
 * [public ctor takes BlockPos, no init()/setBlockPos needed], mgr.addEffect->add).
 */
public class RenderingUtils {

    private static final RandomSource rand = RandomSource.create();
    private static BlockAndTintGetter plainRenderWorld = null;

    public static long getPositionSeed(BlockPos pos) {
        long seed = 1553015L;
        seed ^= pos.getX();
        seed ^= pos.getY();
        seed ^= pos.getZ();
        return seed;
    }

    @Nullable
    public static TextureAtlasSprite getParticleTexture(FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        ResourceLocation still = IClientFluidTypeExtensions.of(stack.getFluid()).getStillTexture(stack);
        if (still == null || MissingTextureAtlasSprite.getLocation().equals(still)) {
            return null;
        }
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
    }

    @Nullable
    public static TextureAtlasSprite getParticleTexture(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        ItemModelShaper imm = Minecraft.getInstance().getItemRenderer().getItemModelShaper();
        BakedModel mdl = imm.getItemModel(stack);
        if (mdl.equals(imm.getModelManager().getMissingModel())) {
            return null;
        }
        return mdl.getParticleIcon(ModelData.EMPTY);
    }

    @Nullable
    public static TextureAtlasSprite getParticleTexture(BlockState state, @Nullable BlockPos positionHint) {
        Level world = Minecraft.getInstance().level;
        if (world == null) {
            return null;
        }
        BlockPos pos = positionHint != null ? positionHint : BlockPos.ZERO;
        try {
            if (state.isAir()) {
                return null;
            }
        } catch (Exception exc) {
            return null;
        }
        return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
    }

    //Straight up ripped off of MC code.
    public static void playBlockBreakParticles(BlockPos pos, @Nullable BlockState actualState, BlockState particleState) {
        ClientLevel world = Minecraft.getInstance().level;
        ParticleEngine mgr = Minecraft.getInstance().particleEngine;

        VoxelShape voxelshape;
        try {
            voxelshape = actualState == null ? Shapes.block() : actualState.getShape(world, pos);
        } catch (Exception exc) {
            voxelshape = Shapes.block();
        }
        voxelshape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double xDist = Math.min(1, maxX - minX);
            double yDist = Math.min(1, maxY - minY);
            double zDist = Math.min(1, maxZ - minZ);
            double i = Math.max(2, Mth.ceil(xDist / 0.25D));
            double j = Math.max(2, Mth.ceil(yDist / 0.25D));
            double k = Math.max(2, Mth.ceil(zDist / 0.25D));

            for (int xx = 0; xx < i; ++xx) {
                for (int yy = 0; yy < j; ++yy) {
                    for (int zz = 0; zz < k; ++zz) {

                        double d4 = (xx + 0.5D) / i;
                        double d5 = (yy + 0.5D) / j;
                        double d6 = (zz + 0.5D) / k;
                        double d7 = d4 * xDist + minX;
                        double d8 = d5 * yDist + minY;
                        double d9 = d6 * zDist + minZ;

                        TerrainParticle p = new TerrainParticle(world,
                                pos.getX() + d7, pos.getY() + d8, pos.getZ() + d9,
                                d4 - 0.5D, d5 - 0.5D, d6 - 0.5D,
                                particleState, pos);
                        mgr.add(p);
                    }
                }
            }

        });
    }

    public static Color clampToColor(int rgb) {
        return clampToColorWithMultiplier(rgb, 1F);
    }

    public static Color clampToColorWithMultiplier(int rgb, float mul) {
        int r = ((rgb >> 16) & 0xFF);
        int g = ((rgb >> 8)  & 0xFF);
        int b = ((rgb >> 0)  & 0xFF);
        return new Color(
                Mth.clamp((int) (((float) r) * mul), 0, 255),
                Mth.clamp((int) (((float) g) * mul), 0, 255),
                Mth.clamp((int) (((float) b) * mul), 0, 255));
    }

    public static Color clampToColor(int r, int g, int b) {
        return new Color(
                Mth.clamp((int) (((float) r)), 0, 255),
                Mth.clamp((int) (((float) g)), 0, 255),
                Mth.clamp((int) (((float) b)), 0, 255));
    }

    public static boolean canEffectExist(EntityComplexFX fx) {
        Entity view = Minecraft.getInstance().getCameraEntity();
        if (view == null) {
            view = Minecraft.getInstance().player;
        }
        if (view == null) {
            return false;
        }
        return fx.getPosition().distanceSquared(view) <= RenderingConfig.CONFIG.getMaxEffectRenderDistanceSq();
    }

    public static void translate(PoseStack renderStack, float x, float y, float z, Consumer<PoseStack> fn) {
        renderStack.pushPose();
        renderStack.translate(x, y, z);
        fn.accept(renderStack);
        renderStack.popPose();
    }

    public static void draw(VertexFormat.Mode drawMode, VertexFormat format, Consumer<BufferBuilder> fn) {
        draw(drawMode, format, bufferBuilder -> {
            fn.accept(bufferBuilder);
            return null;
        });
    }

    public static <R> R draw(VertexFormat.Mode drawMode, VertexFormat format, Function<BufferBuilder, R> fn) {
        // PORT (1.20.1): immediate-mode draws need a core shader matching the vertex format (the old
        // fixed-function pipeline is gone). Set it here so callers (GUI rects, sky, effects) don't each
        // have to. Textures still come from RenderSystem.setShaderTexture / AbstractRenderableTexture#bindTexture.
        RenderSystem.setShader(shaderForFormat(format));
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(drawMode, format);
        R result = fn.apply(buf);
        finishDrawing(buf);
        return result;
    }

    private static java.util.function.Supplier<net.minecraft.client.renderer.ShaderInstance> shaderForFormat(VertexFormat format) {
        if (format == DefaultVertexFormat.POSITION) {
            return GameRenderer::getPositionShader;
        }
        if (format == DefaultVertexFormat.POSITION_TEX) {
            return GameRenderer::getPositionTexShader;
        }
        if (format == DefaultVertexFormat.POSITION_COLOR) {
            return GameRenderer::getPositionColorShader;
        }
        // POSITION_COLOR_TEX (the GUI / most effect immediate draws) and anything else.
        return GameRenderer::getPositionColorTexShader;
    }

    public static void finishDrawing(BufferBuilder buf) {
        finishDrawing(buf, null);
    }

    public static void finishDrawing(BufferBuilder buf, @Nullable RenderType type) {
        if (buf.building()) {
            if (type != null) {
                type.end(buf, VertexSorting.DISTANCE_TO_ORIGIN);
            } else {
                //1.20.1: the immediate-mode draw now requires the caller to have
                //set up a shader via RenderSystem.setShader(...) (replaces the old
                //fixed-function GL state the caller used to set).
                BufferUploader.drawWithShader(buf.end());
            }
        }
    }

    public static void refreshDrawing(VertexConsumer vb, RenderType type) {
        if (vb instanceof BufferBuilder) {
            type.end((BufferBuilder) vb, VertexSorting.DISTANCE_TO_ORIGIN);
            ((BufferBuilder) vb).begin(type.mode(), type.format());
        }
    }

    public static int renderInWorldText(FormattedText text, Color color, Vector3 at, PoseStack renderStack, float pTicks, boolean facePlayer) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        return renderInWorldText(text, color, 0.02F * (Minecraft.getInstance().options.guiScale().get() / scale), at, renderStack, pTicks, facePlayer);
    }

    public static int renderInWorldText(FormattedText text, Color color, float scale, Vector3 at, PoseStack renderStack, float pTicks, boolean facePlayer) {
        Font fr = Minecraft.getInstance().font;

        renderStack.pushPose();
        renderStack.translate(at.getX(), at.getY(), at.getZ());
        renderStack.scale(scale, -scale, scale);

        if (facePlayer) {
            Entity le = Minecraft.getInstance().getCameraEntity();
            if (le == null) {
                le = Minecraft.getInstance().player;
            }
            float iYaw = RenderingVectorUtils.interpolate(Mth.wrapDegrees(le.yRotO), Mth.wrapDegrees(le.getYRot()), pTicks);
            renderStack.mulPose(Axis.YP.rotationDegrees(-iYaw + 180F));
        }

        Matrix4f matr = renderStack.last().pose();
        int length = fr.width(text);
        MultiBufferSource.BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        FormattedCharSequence processedText = Language.getInstance().getVisualOrder(text);
        int drawnLength = fr.drawInBatch(processedText, -(length / 2F), 0, color.getRGB(), false, matr, buffers, Font.DisplayMode.NORMAL, 0, LightmapUtil.getPackedFullbrightCoords());
        buffers.endBatch();

        renderStack.popPose();
        return drawnLength;
    }

    public static void renderItemAsEntity(ItemStack stack, PoseStack renderStack, MultiBufferSource buffers, double x, double y, double z, int combinedLight, float pTicks, int age) {
        //1.20.1: ItemEntity#age is public (no AT needed); hoverStart->final bobOffs (left default);
        //ReflectionHelper.setSkipItemPhysicsRender dropped. EntityRenderDispatcher#render translates the
        //PoseStack by (x,y,z) internally, so the offset is applied there (matching the 1.16 renderEntityStatic).
        // PORT (1.20.1): reuse a single ItemEntity instead of allocating one per frame. ItemEntity#bobOffs is
        // a final per-entity random spin phase; a fresh entity every frame re-randomised the rotation each
        // frame, making the rendered item (e.g. the well's catalyst crystal) flicker / spin wildly. Reusing it
        // keeps bobOffs stable, giving the smooth age-based vanilla item spin.
        Level level = Minecraft.getInstance().level;
        if (sharedRenderItemEntity == null || sharedRenderItemEntity.level() != level) {
            sharedRenderItemEntity = new ItemEntity(level, x, y, z, stack);
        }
        sharedRenderItemEntity.setItem(stack);
        sharedRenderItemEntity.age = age;
        Minecraft.getInstance().getEntityRenderDispatcher().render(sharedRenderItemEntity, x, y, z, 0F, pTicks, renderStack, buffers, combinedLight);
    }

    private static ItemEntity sharedRenderItemEntity = null;

    public static void renderItemStackGUI(PoseStack renderStack, ItemStack stack, @Nullable String alternativeText) {
        renderStack.pushPose();
        renderStack.translate(0, 0, 100F);
        Font font = IClientItemExtensions.of(stack).getFont(stack, IClientItemExtensions.FontContext.ITEM_COUNT);
        if (font == null) {
            font = Minecraft.getInstance().font;
        }
        renderTranslucentItemStackModelGUI(stack, renderStack, Color.WHITE, Blending.DEFAULT, 255);
        mcdefault_renderItemOverlayIntoGUI(font, renderStack, stack, Minecraft.getInstance().getFrameTime(), alternativeText);

        renderStack.popPose();
    }

    public static void renderTranslucentItemStack(ItemStack stack, PoseStack renderStack, float pTicks) {
        renderTranslucentItemStack(stack, renderStack, pTicks, Color.WHITE, 25);
    }

    public static void renderTranslucentItemStack(ItemStack stack, PoseStack renderStack, float pTicks, Color overlayColor, int alpha) {
        renderStack.pushPose();

        // EntityItemRenderer entity bobbing
        float sinBobY = Mth.sin((ClientScheduler.getClientTick() + pTicks) / 10.0F) * 0.1F + 0.1F;
        renderStack.translate(0, sinBobY, 0);
        float ageRotate = ((ClientScheduler.getClientTick() + pTicks) / 20.0F);
        renderStack.mulPose(Axis.YP.rotation(ageRotate));

        renderTranslucentItemStackModelGround(stack, renderStack, overlayColor, Blending.PREALPHA, alpha);

        renderStack.popPose();
    }

    public static void renderTranslucentItemStackModelGround(ItemStack stack, PoseStack renderStack, Color overlayColor, Blending blendMode, int alpha) {
        BakedModel bakedModel = getItemModel(stack);
        bakedModel = bakedModel.applyTransform(ItemDisplayContext.GROUND, renderStack, false);

        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);

        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        renderItemModelWithColor(stack, ItemDisplayContext.GROUND, bakedModel, renderStack, (renderType) -> {
            RenderTypeDecorator decorated = RenderTypeDecorator.wrapSetup(renderType, () -> {
                RenderSystem.enableBlend();
                blendMode.apply();
            }, () -> {
                Blending.DEFAULT.apply();
                RenderSystem.disableBlend();
            });
            return buffer.getBuffer(decorated);
        }, LightmapUtil.getPackedFullbrightCoords(), OverlayTexture.NO_OVERLAY, overlayColor, alpha);
        buffer.endBatch();
    }

    public static void renderTranslucentItemStackModelGUI(ItemStack stack, PoseStack renderStack, Color overlayColor, Blending blendMode, int alpha) {
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);

        RenderSystem.enableBlend();
        blendMode.apply();

        renderStack.pushPose();
        renderStack.translate(8.0F, 8.0F, 0.0F);
        renderStack.scale(16.0F, -16.0F, 16.0F);

        BakedModel bakedModel = getItemModel(stack).applyTransform(ItemDisplayContext.GUI, renderStack, false);
        boolean isSideLit = bakedModel.usesBlockLight();
        if (!isSideLit) {
            Lighting.setupForFlatItems();
        }

        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        renderItemModelWithColor(stack, ItemDisplayContext.GUI, bakedModel, renderStack, buffer,
                LightmapUtil.getPackedFullbrightCoords(), OverlayTexture.NO_OVERLAY, overlayColor, Mth.clamp(alpha, 0, 255));
        buffer.endBatch();

        if (!isSideLit) {
            Lighting.setupFor3DItems();
        }

        Blending.DEFAULT.apply();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        renderStack.popPose();
    }

    public static void mcdefault_renderItemOverlayIntoGUI(Font fr, PoseStack renderStack, ItemStack stack, float pTicks, @Nullable String text) {
        if (stack.isEmpty()) {
            return;
        }
        renderStack.pushPose();
        renderStack.translate(0, 0, 100F);
        if (stack.getCount() > 1 || text != null) {
            Component display = Component.literal(ObjectUtils.firstNonNull(text, String.valueOf(stack.getCount())));
            int length = fr.width(display);

            renderStack.pushPose();
            renderStack.translate(17 - length, 9, 0);
            RenderingDrawUtils.renderStringAt(display, renderStack, fr, 0xFFFFFFFF, true);
            renderStack.popPose();
        }

        if (stack.isBarVisible()) {
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();

            int barWidth = stack.getBarWidth();
            int color = stack.getBarColor();

            RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
            RenderingUtils.draw(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX, buf -> {
                RenderingGuiUtils.rect(buf, renderStack, 2, 13, 0, 13, 2)
                        .color(0, 0, 0, 255)
                        .draw();
                RenderingGuiUtils.rect(buf, renderStack, 2, 13, 0, barWidth, 1)
                        .color(color >> 16 & 255, color >> 8 & 255, color & 255, 255)
                        .draw();
            });

            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
        }

        LocalPlayer player = Minecraft.getInstance().player;
        float cooldownPercent = player == null ? 0F : player.getCooldowns().getCooldownPercent(stack.getItem(), pTicks);
        if (cooldownPercent > 0F) {
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
            RenderingUtils.draw(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX, buf -> {
                RenderingGuiUtils.rect(buf, renderStack, 0, 16F * (1F - cooldownPercent), 0, 16, 16F * cooldownPercent)
                        .color(255, 255, 255, 127)
                        .draw();
            });

            RenderSystem.enableDepthTest();
        }
        renderStack.popPose();
    }

    private static BakedModel getItemModel(ItemStack stack) {
        return Minecraft.getInstance().getItemRenderer().getModel(stack, Minecraft.getInstance().level, Minecraft.getInstance().player, 0);
    }

    private static void renderItemModelWithColor(ItemStack stack, net.minecraft.world.item.ItemDisplayContext transformType, BakedModel model, PoseStack renderStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, Color c, int alpha) {
        if (!stack.isEmpty()) {
            renderStack.pushPose();
            renderStack.translate(-0.5, -0.5, -0.5);

            boolean renderThirdPersonView = transformType == ItemDisplayContext.GUI ||
                    transformType == ItemDisplayContext.GROUND ||
                    transformType == ItemDisplayContext.FIXED;

            if (model.isCustomRenderer() || (stack.getItem() == Items.TRIDENT && !renderThirdPersonView)) {
                int[] colors = new int[] { c.getRed(), c.getGreen(), c.getBlue(), alpha };
                MultiBufferSource decoratedBuffer = type -> BufferDecoratorBuilder.withColor((r, g, b, a) -> colors).decorate(buffer.getBuffer(type));
                IClientItemExtensions.of(stack).getCustomRenderer().renderByItem(stack, transformType, renderStack, decoratedBuffer, combinedLight, combinedOverlay);
            } else {
                //1.20.1: layered/render-pass models replace the old isLayered()/getLayerModels()
                for (BakedModel layer : model.getRenderPasses(stack, true)) {
                    for (RenderType rType : layer.getRenderTypes(stack, true)) {
                        VertexConsumer vertexBuilder;

                        //Wth are you doing here mojang. Taken from ItemRenderer#renderItem
                        if (stack.getItem() instanceof CompassItem && stack.hasFoil()) {
                            renderStack.pushPose();
                            PoseStack.Pose topEntry = renderStack.last();

                            if (transformType == ItemDisplayContext.GUI) {
                                topEntry.pose().scale(0.5F);
                            } else if (transformType.firstPerson()) {
                                topEntry.pose().scale(0.75F);
                            }
                            vertexBuilder = ItemRenderer.getCompassFoilBuffer(buffer, rType, topEntry);
                            renderStack.popPose();
                        } else {
                            vertexBuilder = ItemRenderer.getFoilBuffer(buffer, rType, true, stack.hasFoil());
                        }

                        renderColoredItemModel(stack, layer, renderStack, vertexBuilder, combinedLight, combinedOverlay, c, alpha);
                    }
                }
            }

            renderStack.popPose();
        }
    }

    private static void renderColoredItemModel(ItemStack stack, BakedModel model, PoseStack renderStack, VertexConsumer buffer, int combinedLight, int combinedOverlay, Color color, int alpha) {
        Color alphaColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        RandomSource renderRand = RandomSource.create();
        ModelData data = ModelData.EMPTY;
        for (Direction dir : Direction.values()) {
            renderRand.setSeed(42);
            renderColoredQuads(buffer, renderStack, model.getQuads(null, dir, renderRand, data, null), alphaColor, combinedLight, combinedOverlay, stack);
        }

        renderRand.setSeed(42);
        renderColoredQuads(buffer, renderStack, model.getQuads(null, null, renderRand, data, null), alphaColor, combinedLight, combinedOverlay, stack);
    }

    private static void renderColoredQuads(VertexConsumer vb, PoseStack renderStack, List<BakedQuad> quads, Color color, int combinedLight, int combinedOverlay, ItemStack stack) {
        boolean useOverlayColors = (color.getRGB() & 0xFFFFFF) == 0xFFFFFF && !stack.isEmpty();
        int i = 0;

        ItemColors itemColors = Minecraft.getInstance().getItemColors();
        for (int j = quads.size(); i < j; ++i) {
            BakedQuad bakedquad = quads.get(i);
            int col = color.getRGB();
            if (useOverlayColors && bakedquad.isTinted()) {
                col = itemColors.getColor(stack, bakedquad.getTintIndex());
            }

            float r = (col >> 16 & 255) / 255F;
            float g = (col >> 8 & 255) / 255F;
            float b = (col & 255) / 255F;
            float a = color.getAlpha() / 255F;

            vb.putBulkData(renderStack.last(), bakedquad, r, g, b, a, combinedLight, combinedOverlay, true);
        }
    }

    public static void renderSimpleBlockModel(BlockState state, PoseStack renderStack, VertexConsumer vb) {
        renderSimpleBlockModel(state, renderStack, vb, BlockPos.ZERO, null, false);
    }

    public static void renderSimpleBlockModel(BlockState state, PoseStack renderStack, VertexConsumer vb, BlockPos pos, @Nullable BlockEntity te, boolean checkRenderSide) {
        if (plainRenderWorld == null) {
            plainRenderWorld = new EmptyRenderWorld(() -> RegistryUtil.client().getValue(Registries.BIOME, Biomes.PLAINS));
        }

        RenderShape brt = state.getRenderShape();
        if (brt == RenderShape.INVISIBLE) {
            return;
        }
        BlockRenderDispatcher brd = Minecraft.getInstance().getBlockRenderer();
        ModelData data = ModelData.EMPTY;
        if (te != null) {
            data = te.getModelData();
        }
        brd.renderBatched(state, pos, plainRenderWorld, renderStack, vb, checkRenderSide, rand, data, null);
    }

    public static void renderSimpleBlockModelCurrentWorld(BlockState state, PoseStack renderStack, VertexConsumer buf, int combinedOverlayIn) {
        renderSimpleBlockModelCurrentWorld(state, renderStack, buf, BlockPos.ZERO, null, combinedOverlayIn, false);
    }

    public static void renderSimpleBlockModelCurrentWorld(BlockState state, PoseStack renderStack, VertexConsumer buf, BlockPos pos, @Nullable BlockEntity te, int combinedOverlayIn, boolean checkRenderSide) {
        RenderShape brt = state.getRenderShape();
        if (brt == RenderShape.INVISIBLE) {
            return;
        }
        BlockRenderDispatcher brd = Minecraft.getInstance().getBlockRenderer();
        ModelData data = ModelData.EMPTY;
        if (te != null) {
            data = te.getModelData();
        }
        if (brt == RenderShape.MODEL) {
            BakedModel model = brd.getBlockModel(state);
            ModelBlockRenderer renderer = brd.getModelRenderer();
            renderer.tesselateBlock(Minecraft.getInstance().level, model, state, pos, renderStack, buf, checkRenderSide, rand, state.getSeed(pos), combinedOverlayIn, data, null);
        }
    }
}
