/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.util.sound.CategorizedSoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static hellfirepvp.astralsorcery.common.lib.SoundsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistrySounds
 * Created by HellFirePvP
 * Date: 02.08.2019 / 21:20
 */
public class RegistrySounds {

    private RegistrySounds() {}

    // PORT (1.20.1): the legacy RegistryEvent.Register + RegistryPrimer + setRegistryName
    // flow is removed in Forge 1.20.1. Sounds are now registered through a DeferredRegister
    // bound to the mod event bus. The SoundsAS holder fields stay plain mutable statics
    // (matching the other *AS holders, so consumers need no .get() change) and are assigned
    // from inside the registry supplier, which Forge invokes exactly once when the
    // SoundEvent is constructed during registry population.
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AstralSorcery.MODID);

    public static void register(IEventBus modEventBus) {
        register("block_coloredlens_attach", SoundSource.BLOCKS, v -> BLOCK_COLOREDLENS_ATTACH = v);

        register("craft_attunement", SoundSource.MASTER, v -> CRAFT_ATTUNEMENT = v);
        register("craft_finish", SoundSource.BLOCKS, v -> CRAFT_FINISH = v);

        register("altar_craft_start", SoundSource.BLOCKS, v -> ALTAR_CRAFT_START = v);
        register("altar_craft_finish", SoundSource.BLOCKS, v -> ALTAR_CRAFT_FINISH = v);
        register("altar_craft_loop_t1", SoundSource.BLOCKS, v -> ALTAR_CRAFT_LOOP_T1 = v);
        register("altar_craft_loop_t2", SoundSource.BLOCKS, v -> ALTAR_CRAFT_LOOP_T2 = v);
        register("altar_craft_loop_t3", SoundSource.BLOCKS, v -> ALTAR_CRAFT_LOOP_T3 = v);
        register("altar_craft_loop_t4", SoundSource.BLOCKS, v -> ALTAR_CRAFT_LOOP_T4 = v);
        register("altar_craft_loop_t4_waiting", SoundSource.BLOCKS, v -> ALTAR_CRAFT_LOOP_T4_WAITING = v);

        register("attunement_altar_idle_loop", SoundSource.BLOCKS, v -> ATTUNEMENT_ATLAR_IDLE = v);
        register("attunement_altar_player_attune", SoundSource.BLOCKS, v -> ATTUNEMENT_ATLAR_PLAYER_ATTUNE = v);
        register("attunement_altar_item_start", SoundSource.BLOCKS, v -> ATTUNEMENT_ATLAR_ITEM_START = v);
        register("attunement_altar_item_finish", SoundSource.BLOCKS, v -> ATTUNEMENT_ATLAR_ITEM_FINISH = v);
        register("attunement_altar_item_loop", SoundSource.BLOCKS, v -> ATTUNEMENT_ATLAR_ITEM_LOOP = v);

        register("infuser_craft_start", SoundSource.BLOCKS, v -> INFUSER_CRAFT_START = v);
        register("infuser_craft_loop", SoundSource.BLOCKS, v -> INFUSER_CRAFT_LOOP = v);
        register("infuser_craft_finish", SoundSource.BLOCKS, v -> INFUSER_CRAFT_FINISH = v);

        register("perk_seal", SoundSource.PLAYERS, v -> PERK_SEAL = v);
        register("perk_unseal", SoundSource.PLAYERS, v -> PERK_UNSEAL = v);
        register("perk_unlock", SoundSource.PLAYERS, v -> PERK_UNLOCK = v);
        register("illumination_wand_highlight", SoundSource.BLOCKS, v -> ILLUMINATION_WAND_HIGHLIGHT = v);
        register("illumination_wand_unhighlight", SoundSource.BLOCKS, v -> ILLUMINATION_WAND_UNHIGHLIGHT = v);
        register("illumination_wand_light", SoundSource.BLOCKS, v -> ILLUMINATION_WAND_LIGHT = v);

        register("gui_journal_close", SoundSource.MASTER, v -> GUI_JOURNAL_CLOSE = v);
        register("gui_journal_page", SoundSource.MASTER, v -> GUI_JOURNAL_PAGE = v);

        SOUNDS.register(modEventBus);
    }

    private static void register(String name, SoundSource category, Consumer<CategorizedSoundEvent> holder) {
        ResourceLocation res = AstralSorcery.key(name);
        SOUNDS.register(name, () -> {
            CategorizedSoundEvent sound = new CategorizedSoundEvent(res, category);
            holder.accept(sound);
            return sound;
        });
    }

}
