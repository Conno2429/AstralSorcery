/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client.screen.journal.overlay;

import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournal;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournalPerkTree;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournalProgression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ScreenJournalOverlay
 * Created by HellFirePvP
 * Date: 04.08.2019 / 09:11
 */
public abstract class ScreenJournalOverlay extends ScreenJournal {

    private final ScreenJournal origin;

    protected ScreenJournalOverlay(Component titleIn, ScreenJournal origin) {
        super(titleIn, origin.getGuiHeight(), origin.getGuiWidth(), NO_BOOKMARK);
        this.origin = origin;
    }

    @Override
    public boolean isPauseScreen() {
        return origin.isPauseScreen();
    }

    @Override
    protected void init() {
        // PORT (1.20.1): Screen#init(Minecraft,int,int) is final now; override the protected init() and
        // re-init the origin screen (rendered behind the overlay) with the current dimensions.
        super.init();

        origin.init(Minecraft.getInstance(), this.width, this.height);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float pTicks) {
        super.render(guiGraphics, mouseX, mouseY, pTicks);

        origin.render(guiGraphics, 0, 0, pTicks);
    }

    @Override
    protected boolean shouldRightClickCloseScreen(double mouseX, double mouseY) {
        return true;
    }

    @Override
    public void onClose() {
        // PORT (1.20.1): Screen#closeScreen was removed; the "return to origin" close + the re-init cleanup
        // both fold into onClose() (WidthHeightScreen calls onClose() for ESC and right-click close).
        if (origin instanceof ScreenJournalProgression) {
            ((ScreenJournalProgression) origin).expectReInit();
        }

        if (origin instanceof ScreenJournalPerkTree) {
            ((ScreenJournalPerkTree) origin).expectReinit = true;
        }

        Minecraft.getInstance().setScreen(this.origin);
    }

    @Override
    public boolean charTyped(char charCode, int keyModifiers) {
        if (super.charTyped(charCode, keyModifiers)) {
            return true;
        }

        if (Minecraft.getInstance().screen != this && Minecraft.getInstance().screen != origin) {
            Minecraft.getInstance().setScreen(origin);
            return true;
        }
        return false;
    }
}
