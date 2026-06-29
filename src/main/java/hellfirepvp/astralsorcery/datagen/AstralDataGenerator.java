/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.datagen;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.datagen.assets.AstralBlockStateMappingProvider;
import hellfirepvp.astralsorcery.datagen.data.advancements.AstralAdvancementProvider;
import hellfirepvp.astralsorcery.datagen.data.loot.AstralLootTableProvider;
import hellfirepvp.astralsorcery.datagen.data.perks.AstralPerkTreeProvider;
import hellfirepvp.astralsorcery.datagen.data.recipes.AstralRecipeProvider;
import hellfirepvp.astralsorcery.datagen.data.tags.AstralBiomeTagsProvider;
import hellfirepvp.astralsorcery.datagen.data.tags.AstralBlockTagsProvider;
import hellfirepvp.astralsorcery.datagen.data.tags.AstralItemTagsProvider;
import hellfirepvp.astralsorcery.datagen.data.worldgen.AstralWorldGenProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: AstralDataGenerator
 * Created by HellFirePvP
 * Date: 06.03.2020 / 20:11
 */
//Annotation used to separate this code initialization cleanly from everything else.
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class AstralDataGenerator {

    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        if (!AstralSorcery.isDoingDataGeneration()) {
            return;
        }

        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        gen.addProvider(event.includeServer(), new AstralAdvancementProvider(output));
        AstralBlockTagsProvider blockTagGen = new AstralBlockTagsProvider(output, lookupProvider, fileHelper);
        gen.addProvider(event.includeServer(), blockTagGen);
        gen.addProvider(event.includeServer(), new AstralItemTagsProvider(output, lookupProvider, blockTagGen.contentsGetter(), fileHelper));
        gen.addProvider(event.includeServer(), new AstralLootTableProvider(output));
        gen.addProvider(event.includeServer(), new AstralRecipeProvider(output));
        gen.addProvider(event.includeServer(), new AstralPerkTreeProvider(output));
        gen.addProvider(event.includeServer(), new AstralWorldGenProvider(output, lookupProvider));
        gen.addProvider(event.includeServer(), new AstralBiomeTagsProvider(output, lookupProvider, fileHelper));

        gen.addProvider(event.includeClient(), new AstralBlockStateMappingProvider(output, fileHelper));
    }
}
