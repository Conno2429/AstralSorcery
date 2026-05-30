/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.resource;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AssetLibrary
 * Created by HellFirePvP
 * Date: 09.08.2016 / 11:00
 *
 * 1.20.1 port note: REDUCED to the isReloading() core that the effect-handler
 * ring (EffectHandler/EffectRegistrar) consumes. The texture-loading API
 * (loadReference/loadTexture/loadGeneratedResource) + the resource-reload
 * listener were dropped: they depend on the still-blocked asset-loading
 * subsystem (AssetLoader -> WavefrontObject VBO redesign, GeneratedResource)
 * AND on the Forge resource-reload API removed in 1.20.1
 * (ISelectiveResourceReloadListener / VanillaResourceType / IResourceType).
 * Re-add the loading + reload-listener half when the asset-loading subsystem
 * lands (it also re-enables AstralSkyRenderer.INSTANCE.reset() on reload).
 */
public class AssetLibrary {

    public static AssetLibrary INSTANCE = new AssetLibrary();
    private static boolean reloading = false;

    private AssetLibrary() {}

    public static boolean isReloading() {
        return reloading;
    }

}
