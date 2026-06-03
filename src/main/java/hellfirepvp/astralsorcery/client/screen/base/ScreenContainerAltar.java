/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.screen.base;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import hellfirepvp.astralsorcery.client.lib.SpritesAS;
import hellfirepvp.astralsorcery.client.lib.TexturesAS;
import hellfirepvp.astralsorcery.client.resource.SpriteSheetResource;
import hellfirepvp.astralsorcery.client.util.RenderingGuiUtils;
import hellfirepvp.astralsorcery.client.util.RenderingUtils;
import hellfirepvp.astralsorcery.common.container.ContainerAltarBase;
import hellfirepvp.astralsorcery.common.crafting.recipe.SimpleAltarRecipe;
import hellfirepvp.astralsorcery.common.crafting.recipe.SimpleAltarRecipeContext;
import hellfirepvp.astralsorcery.common.lib.RecipeTypesAS;
import hellfirepvp.astralsorcery.common.tile.altar.TileAltar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fml.LogicalSide;

import javax.annotation.Nullable;
import java.awt.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ScreenContainerAltar
 * Created by HellFirePvP
 * Date: 15.08.2019 / 17:08
 */
public abstract class ScreenContainerAltar<T extends ContainerAltarBase> extends ScreenCustomContainer<T> {

    public ScreenContainerAltar(T screenContainer, Inventory inv, Component name, int width, int height) {
        super(screenContainer, inv, name, width, height);
    }

    @Nullable
    public SimpleAltarRecipe findRecipe(boolean ignoreStarlightRequirement) {
        TileAltar ta = getMenu().getTileEntity();
        return RecipeTypesAS.TYPE_ALTAR.findRecipe(new SimpleAltarRecipeContext(Minecraft.getInstance().player, LogicalSide.CLIENT, ta)
                .setIgnoreStarlightRequirement(ignoreStarlightRequirement));
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.enableDepthTest();
        this.renderGuiBackground(guiGraphics.pose(), partialTicks, mouseX, mouseY);
        super.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
    }

    protected void renderStarlightBar(PoseStack renderStack, int offsetX, int offsetZ, int width, int height) {
        TileAltar altar = this.getMenu().getTileEntity();

        TexturesAS.TEX_BLACK.bindTexture();
        RenderingUtils.draw(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX, buf -> {
            RenderingGuiUtils.rect(buf, renderStack, leftPos + offsetX, topPos + offsetZ, 0, width, height)
                    .draw();
        });

        float percFilled;
        Color barColor;
        if (altar.hasMultiblock()) {
            percFilled = altar.getAmbientStarlightPercent();
            barColor = Color.WHITE;
        } else {
            percFilled = 1.0F;
            barColor = Color.RED;
        }

        if (percFilled > 0) {
            SpriteSheetResource spriteStarlight = SpritesAS.SPR_STARLIGHT_STORE;
            spriteStarlight.getResource().bindTexture();

            int tick = altar.getTicksExisted();
            Tuple<Float, Float> uvOffset = spriteStarlight.getUVOffset(tick);
            RenderingUtils.draw(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX, buf -> {
                RenderingGuiUtils.rect(buf, renderStack, leftPos + offsetX, topPos + offsetZ, 0, (int) (width * percFilled), height)
                        .tex(uvOffset.getA(), uvOffset.getB(), spriteStarlight.getULength() * percFilled, spriteStarlight.getVLength())
                        .color(barColor)
                        .draw();
            });

            if (altar.hasMultiblock()) {
                SimpleAltarRecipe aar = findRecipe(true);
                if (aar != null) {
                    int req = aar.getStarlightRequirement();
                    int has = altar.getStoredStarlight();
                    if (has < req) {
                        int max = altar.getAltarType().getStarlightCapacity();
                        float percReq = (float) (req - has) / (float) max;
                        int from = (int) (width * percFilled);
                        int to = (int) (width * percReq);

                        RenderingUtils.draw(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX, buf -> {
                            RenderingGuiUtils.rect(buf, renderStack, leftPos + offsetX + from, topPos + offsetZ, 0, to, height)
                                    .tex(uvOffset.getA() + spriteStarlight.getULength() * percFilled, uvOffset.getB(), spriteStarlight.getULength() * percReq, spriteStarlight.getVLength())
                                    .color(0.2F, 0.5F, 1.0F, 0.4F)
                                    .draw();
                        });
                    }
                }
            }
        }
    }

    public abstract void renderGuiBackground(PoseStack renderStack, float partialTicks, int mouseX, int mouseY);
}
