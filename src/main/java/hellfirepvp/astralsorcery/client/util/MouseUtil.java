/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: MouseUtil
 * Created by HellFirePvP
 * Date: 14.02.2020 / 21:52
 */
public class MouseUtil {

    // PORT (1.20.1): the old preventGuiChange + ScreenEvent.Opening cancel trick is gone. In 1.20.1
    // Minecraft.setScreen(null) NO LONGER fires the cancelable ScreenEvent.Opening (it's skipped for
    // null screens), so the cancel never ran — grabMouse()'s internal setScreen(null) closed the very
    // screen we were trying to keep open (telescope/observatory flashed open then vanished). Worse, the
    // stuck preventGuiChange=true flag would then cancel the NEXT real GUI open. grab() now restores the
    // screen directly instead. Kept as a no-op so the ClientProxy registration call still resolves.
    public static void attachEventListeners(IEventBus eventBus) {
    }

    public static void ungrab() {
        Minecraft.getInstance().mouseHandler.releaseMouse();
    }

    public static void grab() {
        Minecraft mc = Minecraft.getInstance();
        Screen active = mc.screen;
        mc.mouseHandler.grabMouse();
        // grabMouse() flips the grabbed-cursor state we want, but also calls setScreen(null) to return to
        // gameplay. Restore the (already-initialized) screen instance it closed via direct field assign,
        // which avoids a re-init and the (now non-firing) null-screen open event.
        if (active != null && mc.screen == null) {
            mc.screen = active;
        }
    }
}
