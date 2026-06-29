/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.mixin;

import hellfirepvp.astralsorcery.common.util.collision.CollisionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: MixinEntity
 * Created by HellFirePvP
 * Date: 01.01.2022 / 09:52
 *
 * PORT (1.20.1): the 1.16 collideBoundingBoxHeuristically + VoxelShapeSpliterator hooks are gone. Entity
 * collision now resolves through the private {@code Entity#collide(Vec3)}; injecting at its RETURN clamps the
 * already-resolved movement against AS's additional collision boxes (e.g. the Aevitas walkable-air box).
 */
@Mixin(Entity.class)
public class MixinEntity {

    @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
    private void addCustomCollision(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        Entity self = (Entity) (Object) this;
        Vec3 allowedMovement = CollisionHelper.onEntityCollision(cir.getReturnValue(), self);
        if (allowedMovement != null) {
            cir.setReturnValue(allowedMovement);
        }
    }
}
