/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.perk.node.key;

import hellfirepvp.astralsorcery.common.perk.node.KeyPerk;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fml.LogicalSide;

import java.util.UUID;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: KeyEntityReach
 * Created by HellFirePvP
 * Date: 25.08.2020 / 18:31
 */
public class KeyEntityReach extends KeyPerk {

    //1.16 -> 1.20.1 redesign: the old MixinGameRenderer/MixinServerPlayNetHandler/ASM hooks
    //disabled the short entity-pick distance so entity reach matched block reach. 1.20.1 exposes
    //this directly via the Forge ENTITY_REACH attribute (base 3.0), so we raise it to match block
    //reach (base 4.5). The server-side modifier syncs to the client and is honoured by both the
    //client pick raytrace and the server-side interact distance check.
    private static final UUID REACH_MODIFIER_ID = UUID.fromString("5c1b2a4e-6f3d-4c1a-9b6e-0d7f2a8c4e11");
    private static final double ENTITY_REACH_BONUS = 2.0D;

    public KeyEntityReach(ResourceLocation name, float x, float y) {
        super(name, x, y);
    }

    @Override
    public void applyPerkLogic(Player player, LogicalSide side) {
        super.applyPerkLogic(player, side);
        if (side == LogicalSide.SERVER) {
            AttributeInstance instance = getEntityReach(player);
            if (instance != null && instance.getModifier(REACH_MODIFIER_ID) == null) {
                instance.addTransientModifier(new AttributeModifier(
                        REACH_MODIFIER_ID, "astralsorcery:entity_reach", ENTITY_REACH_BONUS, AttributeModifier.Operation.ADDITION));
            }
        }
    }

    @Override
    public void removePerkLogic(Player player, LogicalSide side) {
        super.removePerkLogic(player, side);
        if (side == LogicalSide.SERVER) {
            AttributeInstance instance = getEntityReach(player);
            if (instance != null) {
                instance.removeModifier(REACH_MODIFIER_ID);
            }
        }
    }

    private static AttributeInstance getEntityReach(Player player) {
        Attribute reach = ForgeMod.ENTITY_REACH.get();
        return reach == null ? null : player.getAttribute(reach);
    }
}
