/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.effect.*;
import hellfirepvp.astralsorcery.common.util.NameUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static hellfirepvp.astralsorcery.common.lib.EffectsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryEffects
 * Created by HellFirePvP
 * Date: 26.08.2019 / 19:12
 */
public class RegistryEffects {

    private RegistryEffects() {}

    // PORT (1.20.1): RegistryPrimer + setRegistryName flow removed; MobEffects (formerly Effect)
    // register through a DeferredRegister on the mod bus. The name NameUtil derived from the class
    // (cut "Effect" prefix -> snake_case) is now supplied up front; the effect instance is built
    // lazily during registry population, where attachEventListeners + the EffectsAS holder
    // assignment also run.
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, AstralSorcery.MODID);

    public static void register(IEventBus modEventBus) {
        register(EffectBleed::new, EffectBleed.class, v -> EFFECT_BLEED = v);
        register(EffectCheatDeath::new, EffectCheatDeath.class, v -> EFFECT_CHEAT_DEATH = v);
        register(EffectDropModifier::new, EffectDropModifier.class, v -> EFFECT_DROP_MODIFIER = v);

        EFFECTS.register(modEventBus);
    }

    private static <T extends EffectCustomTexture> void register(Supplier<T> factory, Class<T> type, Consumer<T> holder) {
        EFFECTS.register(NameUtil.fromClass(type, "Effect").getPath(), () -> {
            T effect = factory.get();
            effect.attachEventListeners(MinecraftForge.EVENT_BUS);
            holder.accept(effect);
            return effect;
        });
    }
}
