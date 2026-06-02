/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.data.research;

import hellfirepvp.astralsorcery.AstralSorcery;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.IExtensibleEnum;

import java.util.*;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ResearchProgression
 * Created by HellFirePvP
 * Date: 10.08.2016 / 13:38
 */
public enum ResearchProgression implements IExtensibleEnum {

    DISCOVERY(ProgressionTier.DISCOVERY),
    BASIC_CRAFT(ProgressionTier.BASIC_CRAFT, DISCOVERY),
    ATTUNEMENT(ProgressionTier.ATTUNEMENT, BASIC_CRAFT),
    CONSTELLATION(ProgressionTier.CONSTELLATION_CRAFT, ATTUNEMENT),
    RADIANCE(ProgressionTier.TRAIT_CRAFT, CONSTELLATION),
    BRILLIANCE(ProgressionTier.BRILLIANCE, RADIANCE)
    ;

    private final List<ResearchProgression> preConditions = new LinkedList<>();
    // PORT: restored now that ResearchNode (the journal/render layer) is back in build.
    private final List<ResearchNode> researchNodes = new LinkedList<>();
    private final ProgressionTier requiredProgress;
    private final String unlocName;

    private ResearchProgression(ProgressionTier requiredProgress, ResearchProgression... preConditions) {
        this(requiredProgress, Arrays.asList(preConditions));
    }

    private ResearchProgression(ProgressionTier requiredProgress, List<ResearchProgression> preConditions) {
        this.preConditions.addAll(preConditions);
        this.requiredProgress = requiredProgress;
        this.unlocName = AstralSorcery.MODID + ".journal.research." + name().toLowerCase(Locale.ROOT);
    }

    public static ResearchProgression create(String name, ProgressionTier tier, List<ResearchProgression> preConditions) {
        throw new IllegalStateException("Enum not extended");
    }

    /*public boolean tryStepTo(PlayerEntity player, boolean force) {
        return (force || canStepTo(player)) && ResearchManager.forceUnsafeResearchStep(player, this);
    }

    public boolean canStepTo(PlayerEntity player) {
        PlayerProgress progress = ResearchManager.getProgress(player);
        if (progress == null) return false;
        List<ResearchProgression> playerResearchProgression = progress.getResearchProgression();
        ProgressionTier playerTier = progress.getTierReached();
        return playerTier.isThisLaterOrEqual(requiredProgress) && playerResearchProgression.containsAll(preConditions);
    }*/

    public ProgressionTier getRequiredProgress() {
        return requiredProgress;
    }

    public List<ResearchProgression> getPreConditions() {
        return Collections.unmodifiableList(preConditions);
    }

    public Component getName() {
        return Component.translatable(this.unlocName);
    }

    public Consumer<ResearchNode> getRegistrar() {
        return this::addResearchToGroup;
    }

    void addResearchToGroup(ResearchNode res) {
        for (ResearchNode node : researchNodes) {
            if (node.renderPosX == res.renderPosX &&
                    node.renderPosZ == res.renderPosZ) {
                throw new IllegalArgumentException("Tried to register 2 Research Nodes at the same position at x=" + res.renderPosX + ", z=" + res.renderPosZ + "! " +
                        "Present: " + node.getKey() + " - Tried to set: " + res.getKey());
            }
        }
        this.researchNodes.add(res);
    }

    public List<ResearchNode> getResearchNodes() {
        return researchNodes;
    }

    // PORT: findNode(String) / findProgression(ResearchNode) still cut — they reference a
    // ResearchNode simple-name accessor not present on the ported node. Re-add if a caller needs them.
}
