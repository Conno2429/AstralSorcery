/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import com.google.common.collect.Lists;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.block.base.CustomItemBlock;
import hellfirepvp.astralsorcery.common.item.*;
import hellfirepvp.astralsorcery.common.item.armor.*;
import hellfirepvp.astralsorcery.common.item.crystal.*;
import hellfirepvp.astralsorcery.common.item.dust.*;
import hellfirepvp.astralsorcery.common.item.gem.*;
import hellfirepvp.astralsorcery.common.item.lens.*;
import hellfirepvp.astralsorcery.common.item.tool.*;
import hellfirepvp.astralsorcery.common.item.useables.*;
import hellfirepvp.astralsorcery.common.item.wand.*;
import hellfirepvp.astralsorcery.common.item.base.client.ItemDynamicColor;
import hellfirepvp.astralsorcery.common.util.NameUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import java.util.List;
import java.util.Map;

import static hellfirepvp.astralsorcery.common.lib.ItemsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryItems
 * Created by HellFirePvP
 * Date: 01.06.2019 / 13:57
 */
public class RegistryItems {

    private static final List<ItemDynamicColor> colorItems = Lists.newArrayList();

    private RegistryItems() {}

    // PORT (1.20.1): the legacy RegistryEvent.Register<Item> + RegistryPrimer + Item#setRegistryName
    // flow is removed; items now register through RegisterEvent on the vanilla ITEM registry (same
    // pattern as RegistryBlocks). The creative tab — formerly the anonymous ItemGroup CommonProxy.
    // ITEM_GROUP_AS — is a removed API; in 1.20.1 it is a registry entry built via
    // CreativeModeTab.builder()+displayItems and registered through a DeferredRegister<CreativeModeTab>.
    // Items no longer carry their tab via Item.Properties#group (also removed) — the tab pulls every
    // AstralSorcery-namespaced item in via displayItems instead.
    private static RegisterEvent.RegisterHelper<Item> activeHelper;

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AstralSorcery.MODID);

    static {
        // PORT (1.20.1): icon was new ItemStack(TOME); TOME is not yet in the build, so the tab uses
        // an in-build placeholder icon until the journal/tome ports. The .papers and .crystals tabs
        // (icons CONSTELLATION_PAPER / ROCK_CRYSTAL) are likewise deferred until their items land.
        CREATIVE_TABS.register("astral_sorcery", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + AstralSorcery.MODID))
                .icon(() -> new ItemStack(AQUAMARINE))
                .displayItems((params, output) -> {
                    for (Map.Entry<ResourceKey<Item>, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
                        if (entry.getKey().location().getNamespace().equals(AstralSorcery.MODID)) {
                            output.accept(entry.getValue());
                        }
                    }
                })
                .build());
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryItems::onRegister);
        CREATIVE_TABS.register(modEventBus);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.ITEMS, helper -> {
            activeHelper = helper;
            try {
                registerItems();
                registerItemBlocks();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void registerItems() {
        AQUAMARINE = registerItem(new ItemAquamarine());
        RESONATING_GEM = registerItem(new ItemResonatingGem());
        GLASS_LENS = registerItem(new ItemGlassLens());
        PARCHMENT = registerItem(new ItemParchment());
        STARDUST = registerItem(new ItemStardust());
        CHISEL = registerItem(new ItemChisel());

        // PORT (1.20.1): the 3 items still gated on un-ported deps (kept out of build.gradle) are
        // left commented inline below; everything else registers through RegisterEvent on the
        // vanilla ITEM registry now.
        //STARMETAL_INGOT = registerItem(new ItemStarmetalIngot());

        PERK_GEM_SKY = registerItem(new ItemPerkGemSky());
        PERK_GEM_DAY = registerItem(new ItemPerkGemDay());
        PERK_GEM_NIGHT = registerItem(new ItemPerkGemNight());
        CRYSTAL_AXE = registerItem(new ItemCrystalAxe());
        CRYSTAL_PICKAXE = registerItem(new ItemCrystalPickaxe());
        CRYSTAL_SHOVEL = registerItem(new ItemCrystalShovel());
        CRYSTAL_SWORD = registerItem(new ItemCrystalSword());
        INFUSED_CRYSTAL_AXE = registerItem(new ItemInfusedCrystalAxe());
        INFUSED_CRYSTAL_PICKAXE = registerItem(new ItemInfusedCrystalPickaxe());
        INFUSED_CRYSTAL_SHOVEL = registerItem(new ItemInfusedCrystalShovel());
        INFUSED_CRYSTAL_SWORD = registerItem(new ItemInfusedCrystalSword());

        TOME = registerItem(new ItemTome());
        CONSTELLATION_PAPER = registerItem(new ItemConstellationPaper());
        //ENCHANTMENT_AMULET = registerItem(new ItemEnchantmentAmulet());
        KNOWLEDGE_SHARE = registerItem(new ItemKnowledgeShare());
        WAND = registerItem(new ItemWand());
        RESONATOR = registerItem(new ItemResonator());
        LINKING_TOOL = registerItem(new ItemLinkingTool());
        ILLUMINATION_WAND = registerItem(new ItemIlluminationWand());
        ARCHITECT_WAND = registerItem(new ItemArchitectWand());
        EXCHANGE_WAND = registerItem(new ItemExchangeWand());
        //GRAPPLE_WAND = registerItem(new ItemGrappleWand());
        BLINK_WAND = registerItem(new ItemBlinkWand());
        HAND_TELESCOPE = registerItem(new ItemHandTelescope());
        INFUSED_GLASS = registerItem(new ItemInfusedGlass());

        MANTLE = registerItem(new ItemMantle());

        PERK_SEAL = registerItem(new ItemPerkSeal());
        NOCTURNAL_POWDER = registerItem(new ItemNocturnalPowder());
        ILLUMINATION_POWDER = registerItem(new ItemIlluminationPowder());
        SHIFTING_STAR = registerItem(new ItemShiftingStar());
        SHIFTING_STAR_AEVITAS = registerItem(new ItemShiftingStarAevitas());
        SHIFTING_STAR_ARMARA = registerItem(new ItemShiftingStarArmara());
        SHIFTING_STAR_DISCIDIA = registerItem(new ItemShiftingStarDiscidia());
        SHIFTING_STAR_EVORSIO = registerItem(new ItemShiftingStarEvorsio());
        SHIFTING_STAR_VICIO = registerItem(new ItemShiftingStarVicio());

        COLORED_LENS_FIRE = registerItem(new ItemColoredLensFire());
        COLORED_LENS_BREAK = registerItem(new ItemColoredLensBreak());
        COLORED_LENS_GROWTH = registerItem(new ItemColoredLensGrowth());
        COLORED_LENS_DAMAGE = registerItem(new ItemColoredLensDamage());
        COLORED_LENS_REGENERATION = registerItem(new ItemColoredLensRegeneration());
        COLORED_LENS_PUSH = registerItem(new ItemColoredLensPush());
        COLORED_LENS_SPECTRAL = registerItem(new ItemColoredLensSpectral());

        ROCK_CRYSTAL = registerItem(new ItemRockCrystal());
        ATTUNED_ROCK_CRYSTAL = registerItem(new ItemAttunedRockCrystal());
        CELESTIAL_CRYSTAL = registerItem(new ItemCelestialCrystal());
        ATTUNED_CELESTIAL_CRYSTAL = registerItem(new ItemAttunedCelestialCrystal());
    }

    public static void registerItemBlocks() {
        RegistryBlocks.ITEM_BLOCKS.forEach(RegistryItems::registerItemBlock);
    }

    // PORT (1.20.1): RegistryFluids is not yet in the build.
    /*
    public static void registerFluidContainerItems() {
        RegistryFluids.FLUID_HOLDER_ITEMS.forEach(RegistryItems::registerItem);
    }
    */

    @OnlyIn(Dist.CLIENT)
    public static void registerColors(RegisterColorHandlersEvent.Item itemColorEvent) {
        colorItems.forEach(item -> itemColorEvent.getItemColors().register(item::getColor, (Item) item));
    }

    // PORT (1.20.1): dispense behavior is gated on the liquid-starlight bucket (fluid subsystem);
    // DispenserBlock#registerDispenseBehavior was also renamed to registerBehavior. Deferred.
    /*
    public static void registerDispenseBehaviors() {
        DispenserBlock.registerBehavior(BUCKET_LIQUID_STARLIGHT, FluidContainerDispenseBehavior.getInstance());
    }
    */

    // PORT (1.20.1): client-side item model predicates moved from ItemModelsProperties to
    // net.minecraft.client.renderer.item.ItemProperties (client dist), and these reference
    // tile-gated blocks (CELESTIAL_CRYSTAL_CLUSTER/GEM_CRYSTAL_CLUSTER) + not-yet-ported items
    // (INFUSED_GLASS/KNOWLEDGE_SHARE/RESONATOR). Re-port under the client subsystem once those land.
    /*
    public static void registerItemProperties() {
        // ... ItemProperties.register(INFUSED_GLASS, ...) etc.
    }
    */

    private static void registerItemBlock(CustomItemBlock block) {
        BlockItem itemBlock = (BlockItem) block.createItemBlock(buildItemBlockProperties((Block) block));
        ResourceLocation name = ForgeRegistries.BLOCKS.getKey((Block) block);
        activeHelper.register(name, itemBlock);
    }

    private static <T extends Item> T registerItem(T item) {
        ResourceLocation name = NameUtil.fromClass(item, "Item");
        activeHelper.register(name, item);
        if (item instanceof ItemDynamicColor) {
            colorItems.add((ItemDynamicColor) item);
        }
        return item;
    }

    private static Item.Properties buildItemBlockProperties(Block block) {
        // PORT (1.20.1): Item.Properties#group/setNoRepair/maxStackSize/defaultMaxDamage/containerItem/
        // setISTER/addToolType are all removed or renamed, and the CustomItemBlockProperties branch
        // depends on the (unported) CustomItemBlockProperties interface + removed ToolType API. None
        // of the in-build simple blocks implement CustomItemBlockProperties, so the base properties
        // suffice; re-add the per-block customization once CustomItemBlockProperties ports.
        return new Item.Properties();
    }

}
