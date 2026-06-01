/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;

import java.awt.*;
import java.util.Random;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: EffectCustomTexture
 * Created by HellFirePvP
 * Date: 26.08.2019 / 19:18
 */
public abstract class EffectCustomTexture extends MobEffect {

    protected static final Random rand = new Random();
    private final Color colorAsObj;

    public EffectCustomTexture(MobEffectCategory type, Color color) {
        super(type, color.getRGB());
        this.colorAsObj = color;
    }

    public Color getEffectColor() {
        return this.colorAsObj;
    }

    public void attachEventListeners(IEventBus bus) {}

    // PORT (1.20.1): the custom inventory/HUD texture rendering (getSpriteQuery + renderInventoryEffect/
    // renderHUDEffect) moved off MobEffect onto Forge's IClientMobEffectExtensions and uses the
    // client SpriteQuery/RenderingGuiUtils stack. Restore as a client-only extension with the render overhaul.
}
