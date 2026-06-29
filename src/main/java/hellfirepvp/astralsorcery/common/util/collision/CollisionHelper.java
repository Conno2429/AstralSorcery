/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.util.collision;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import javax.annotation.Nullable;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: CollisionHelper
 * Created by HellFirePvP
 * Date: 19.12.2020 / 10:00
 *
 * PORT (1.20.1): the VoxelShapeSpliterator-based onCollision(..) hook is removed (the spliterator no longer
 * exists). The per-entity path remains and is now invoked at the tail of {@code Entity#collide}: it clamps the
 * already-resolved movement against the handler-supplied additional boxes (e.g. the Aevitas walkable-air box).
 */
public class CollisionHelper {

    @Nullable
    public static Vec3 onEntityCollision(Vec3 allowedMovement, Entity entity) {
        if (!CollisionManager.needsCustomCollision(entity)) {
            return null;
        }
        List<AABB> additionalBoxes = CollisionManager.getAdditionalBoundingBoxes(entity);
        if (additionalBoxes.isEmpty()) {
            return null;
        }
        AABB entityBox = entity.getBoundingBox().inflate(1.0E-7D);
        for (AABB box : additionalBoxes) {
            double newYMovement = Shapes.create(box).collide(Direction.Axis.Y, entityBox, allowedMovement.y);
            allowedMovement = new Vec3(allowedMovement.x, newYMovement, allowedMovement.z);
        }
        return allowedMovement;
    }
}
