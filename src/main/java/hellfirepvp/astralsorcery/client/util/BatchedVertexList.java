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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;

import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BatchedVertexList
 * Created by HellFirePvP
 * Date: 13.01.2020 / 21:03
 */
public class BatchedVertexList {

    private final VertexFormat vFormat;
    private VertexBuffer vbo = null;
    private boolean initialized = false;

    public BatchedVertexList(VertexFormat vFormat) {
        this.vFormat = vFormat;
    }

    public void batch(Consumer<BufferBuilder> batchFn) {
        if (this.initialized) {
            return;
        }

        // PORT (1.20.1): the batch consumer no longer issues begin()/end() itself - the VBO owns the
        // draw-state lifecycle now that BufferBuilder#end returns an immutable RenderedBuffer.
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, this.vFormat);
        batchFn.accept(buf);
        BufferBuilder.RenderedBuffer rendered = buf.end();

        this.vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
        this.vbo.bind();
        this.vbo.upload(rendered);
        VertexBuffer.unbind();

        this.initialized = true;
    }

    public void render(PoseStack renderStack) {
        if (!this.initialized) {
            return;
        }

        this.vbo.bind();
        this.vbo.drawWithShader(renderStack.last().pose(), RenderSystem.getProjectionMatrix(), selectShader());
        VertexBuffer.unbind();
    }

    // PORT (1.20.1): the fixed-function pipeline is gone; VBO rendering binds an explicit core shader
    // matching the batched vertex format (AstralSkyRenderer batches POSITION for the sky/horizon and
    // POSITION_TEX for the star lists). The caller is responsible for binding the texture (via
    // RenderSystem.setShaderTexture / AbstractRenderableTexture#bindTexture) before render() for textured formats.
    private ShaderInstance selectShader() {
        if (this.vFormat == DefaultVertexFormat.POSITION_TEX) {
            return GameRenderer.getPositionTexShader();
        }
        return GameRenderer.getPositionShader();
    }

    public void reset() {
        if (this.vbo != null) {
            this.vbo.close();
        }

        this.initialized = false;
    }
}
