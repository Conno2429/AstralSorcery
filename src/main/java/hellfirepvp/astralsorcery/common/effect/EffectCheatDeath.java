/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.effect;

import hellfirepvp.astralsorcery.common.lib.ColorsAS;
import hellfirepvp.astralsorcery.common.lib.EffectsAS;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.ArrayList;
import java.util.List;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: EffectCheatDeath
 * Created by HellFirePvP
 * Date: 26.08.2019 / 20:06
 */
public class EffectCheatDeath extends EffectCustomTexture {

    public EffectCheatDeath() {
        super(MobEffectCategory.BENEFICIAL, ColorsAS.EFFECT_CHEAT_DEATH);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>(0);
    }

    @Override
    public void attachEventListeners(IEventBus bus) {
        super.attachEventListeners(bus);
        bus.addListener(EventPriority.LOW, this::onDeath);
    }

    private void onDeath(LivingDeathEvent event) {
        LivingEntity le = event.getEntity();
        if (!le.level().isClientSide() && le.hasEffect(EffectsAS.EFFECT_CHEAT_DEATH)) {
            event.setCanceled(true);

            int level = le.getEffect(EffectsAS.EFFECT_CHEAT_DEATH).getAmplifier(); le.removeEffect(EffectsAS.EFFECT_CHEAT_DEATH);
            le.setHealth(Math.min(le.getMaxHealth(), 4 + level * 2));
            le.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2, false, false, true));
            le.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 500, 1, false, false, true));
            List<LivingEntity> others = le.level().getEntitiesOfClass(LivingEntity.class,
                    le.getBoundingBox().inflate(3), (e) -> e.isAlive() && e != le);
            for (LivingEntity lb : others) {
                lb.setSecondsOnFire(10);
                lb.knockback(2F, lb.getX() - le.getX(), lb.getZ() - le.getZ());
            }
            //TODO particles
            //PktParticleEvent ev = new PktParticleEvent(PktParticleEvent.ParticleEventType.PHOENIX_PROC, new Vector3(le.getX(), le.getY(), le.getZ()));
            //PacketChannel.CHANNEL.sendToAllAround(ev, PacketChannel.pointFromPos(le.world, le.getPosition(), 32));
        }
    }
}
