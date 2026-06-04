/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import hellfirepvp.astralsorcery.client.resource.AbstractRenderableTexture;
import hellfirepvp.astralsorcery.client.resource.BlockAtlasTexture;
import hellfirepvp.astralsorcery.client.util.Blending;
import hellfirepvp.astralsorcery.client.util.RenderStateUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;

import java.util.function.Supplier;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RenderStateBuilder
 * Created by HellFirePvP
 * Date: 05.06.2020 / 16:27
 */
public class RenderStateBuilder {

    private final RenderType.CompositeState.CompositeStateBuilder builder;

    private RenderStateBuilder(RenderType.CompositeState.CompositeStateBuilder builder) {
        this.builder = builder;
    }

    public static RenderStateBuilder builder() {
        return new RenderStateBuilder(RenderType.CompositeState.builder());
    }

    public RenderStateBuilder texture(AbstractRenderableTexture texture) {
        this.builder.setTextureState(texture.asState());
        return this;
    }

    public RenderStateBuilder altasTexture() {
        this.builder.setTextureState(BlockAtlasTexture.getInstance().asState());
        return this;
    }

    public RenderStateBuilder disableTexture() {
        this.builder.setTextureState(new RenderStateShard.EmptyTextureStateShard(() -> {}, () -> {}));
        return this;
    }

    public RenderStateBuilder blend(Blending blendMode) {
        this.builder.setTransparencyState(blendMode.asState());
        return this;
    }

    public RenderStateBuilder smoothShade() {
        //1.20.1: ShadeModelState was removed (smooth/flat shading is shader-driven). No-op.
        return this;
    }

    public RenderStateBuilder enableItemRendering() {
        //1.20.1: DiffuseLightingState was removed (diffuse lighting is handled in shaders). No-op.
        return this;
    }

    public RenderStateBuilder disableDepth() {
        this.builder.setDepthTestState(new RenderStateShard.DepthTestStateShard("always", GL11.GL_ALWAYS) {
            @Override
            public void setupRenderState() {
                //For some ungodly reason this might not be reset to disable depth testing by default...
                //I guess we're gonna do it manually then.
                RenderSystem.disableDepthTest();
                super.setupRenderState();
            }
        });
        return this;
    }

    public RenderStateBuilder disableDepthMask() {
        this.builder.setWriteMaskState(new RenderStateUtil.WriteMaskState(true, false));
        return this;
    }

    public RenderStateBuilder enableLighting() {
        this.builder.setLightmapState(new RenderStateShard.LightmapStateShard(true));
        return this;
    }

    public RenderStateBuilder enableDiffuseLighting() {
        //1.20.1: DiffuseLightingState was removed (diffuse lighting is handled in shaders). No-op.
        return this;
    }

    public RenderStateBuilder enableOverlay() {
        this.builder.setOverlayState(new RenderStateShard.OverlayStateShard(true));
        return this;
    }

    public RenderStateBuilder disableCull() {
        this.builder.setCullState(new RenderStateUtil.CullState(false));
        return this;
    }

    public RenderStateBuilder alpha(float alphaThreshold) {
        //1.20.1: AlphaState (the fixed-function alpha test) was removed (now done in shaders). No-op.
        return this;
    }

    public RenderStateBuilder defaultAlpha() {
        return alpha(1F / 255F);
    }

    public RenderStateBuilder particleShaderTarget() {
        this.builder.setOutputState(ParticleTarget.INSTANCE);
        return this;
    }

    // PORT (1.20.1): every CompositeState needs a core shader — the default NO_SHADER yields a null
    // ShaderInstance and crashes in VertexBuffer#_drawWithShader. RegistryRenderTypes#createType sets this
    // by vertex format.
    public RenderStateBuilder shader(Supplier<ShaderInstance> shaderSupplier) {
        this.builder.setShaderState(new RenderStateShard.ShaderStateShard(shaderSupplier));
        return this;
    }

    public RenderType.CompositeState.CompositeStateBuilder vanillaBuilder() {
        return this.builder;
    }

    public RenderType.CompositeState buildAsOverlay() {
        return this.builder.createCompositeState(true);
    }

    public RenderType.CompositeState build() {
        return this.builder.createCompositeState(false);
    }

    private static class ParticleTarget extends RenderStateShard.OutputStateShard {

        private static final ParticleTarget INSTANCE = new ParticleTarget();

        private ParticleTarget() {
            super("as_particle_target", () -> {
                if (Minecraft.getInstance().useShaderTransparency()) {
                    Minecraft.getInstance().levelRenderer.getTranslucentTarget().bindWrite(false);
                }
            }, () -> {
                if (Minecraft.getInstance().useShaderTransparency()) {
                    Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                }
            });
        }
    }
}
