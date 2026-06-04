/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.resource;

import com.mojang.blaze3d.systems.RenderSystem;
import hellfirepvp.astralsorcery.AstralSorcery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BindableResource
 * Created by HellFirePvP
 * Date: 07.05.2016 / 00:50
 */
@OnlyIn(Dist.CLIENT)
public class BindableResource extends AbstractRenderableTexture.Full implements ReloadableResource {

    private AbstractTexture resource = null;
    private String path = null;

    protected BindableResource(ResourceLocation key) {
        super(key);
    }

    BindableResource(String path) {
        // PORT (1.20.1): the key must BE the texture's real ResourceLocation. The old code sanitized the
        // path (':'/'/' -> '_') into an id like astralsorcery:astralsorcery_textures_misc_black.png; that id
        // points at no real file, so any code binding the texture by getKey() (RenderType TextureStateShard,
        // setShaderTexture) made the TextureManager try to load that bogus path -> "Failed to load texture"
        // and garbled GUIs / missing block textures. `path` is already a valid "namespace:textures/.." string.
        this(new ResourceLocation(path));
        this.path = path;
        allocateGlId();
    }

    public String getPath() {
        return path;
    }

    public SpriteSheetResource asSpriteSheet(int rows, int columns) {
        return new SpriteSheetResource(this, rows, columns);
    }

    public void invalidateAndReload() {
        Minecraft.getInstance().getTextureManager().release(this.getKey());
        this.resource = null;
    }

    protected AbstractTexture allocateGlId() {
        if (AssetLibrary.isReloading()) {
            return null;
        }
        TextureManager mgr = Minecraft.getInstance().getTextureManager();
        AbstractTexture resource = mgr.getTexture(this.getKey());
        if (resource != null) {
            return resource;
        }
        mgr.register(this.getKey(), new SimpleTexture(new ResourceLocation(this.getPath())));
        return mgr.getTexture(this.getKey());
    }

    @Override
    public void bindTexture() {
        if (AssetLibrary.isReloading()) {
            return; //we do nothing but wait.
        }
        if (this.resource == null) {
            this.resource = allocateGlId();
        }
        if (this.resource == null) {
            return;
        }
        // PORT (1.20.1): a raw RenderSystem.bindTexture(id) is invisible to the core shader pipeline — the
        // shader samples Sampler0 from RenderSystem's shader-texture slots, not the legacy bound texture.
        // Point Sampler0 at this texture so immediate-mode draws (GUI) and RenderType TextureStateShards
        // actually sample it instead of whatever stale texture was last set.
        RenderSystem.setShaderTexture(0, this.resource.getId());
    }

    @Override
    public RenderStateShard.TextureStateShard asState() {
        return new RenderStateShard.TextureStateShard(this.getKey(), false, false) {
            @Override
            public void setupRenderState() {
                BindableResource.this.bindTexture();
                BindableResource.this.resource.setFilter(false, false);
            }
        };
    }
}
