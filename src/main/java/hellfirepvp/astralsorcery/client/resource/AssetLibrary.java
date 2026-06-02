/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.resource;

import hellfirepvp.astralsorcery.common.util.object.CacheReference;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AssetLibrary
 * Created by HellFirePvP
 * Date: 09.08.2016 / 11:00
 *
 * 1.20.1 port note: the texture-LOADING half (loadReference/loadTexture) is RESTORED now that
 * AssetLoader + WavefrontObject are in-build. STILL DROPPED: (a) the resource-reload LISTENER
 * (ISelectiveResourceReloadListener#onResourceManagerReload + VanillaResourceType/IResourceType
 * removed in 1.20.1) — so the cached textures are not re-resolved on a resource-pack reload (a
 * fidelity TODO; reloadableResources is still tracked for when a 1.20.1 reload hook lands, also
 * re-enabling AstralSkyRenderer.INSTANCE.reset()); (b) loadGeneratedResource (needs the still-OUT
 * GeneratedResource). reloadableResources cast: a concrete BindableResource implements
 * ReloadableResource (the abstract AbstractRenderableTexture does not).
 */
public class AssetLibrary {

    public static AssetLibrary INSTANCE = new AssetLibrary();
    private static boolean reloading = false;

    private static final Map<AssetLoader.SubLocation, Map<String, AbstractRenderableTexture>> loadedTextures = new HashMap<>();
    private static final java.util.List<ReloadableResource> reloadableResources = new java.util.ArrayList<>();

    private AssetLibrary() {}

    public static Supplier<AbstractRenderableTexture> loadReference(AssetLoader.TextureLocation location, String... path) {
        return new CacheReference<>(() -> loadTexture(location, path));
    }

    public static AbstractRenderableTexture loadTexture(AssetLoader.TextureLocation location, String... path) {
        String name = String.join("/", path);
        if (name.endsWith(".png")) {
            throw new IllegalArgumentException("Tried to loadTexture with appended .png from the AssetLibrary!");
        }
        AbstractRenderableTexture resource = loadedTextures.computeIfAbsent(location, l -> new HashMap<>())
                .computeIfAbsent(name, str -> AssetLoader.loadTexture(location, str));
        reloadableResources.add((ReloadableResource) resource);
        return resource;
    }

    public static boolean isReloading() {
        return reloading;
    }

}
