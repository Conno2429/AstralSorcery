/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

// PORT (1.20.1): the FluidAttributes builder was removed in Forge 1.19+. Fluid visual/physical
// attributes now live on a FluidType (registered to ForgeRegistries.FLUID_TYPES); textures are
// supplied through FluidType#initializeClient -> IClientFluidTypeExtensions (client-only, deferred).
// Registration moved off the obsolete RegistryPrimer onto RegisterEvent on the mod bus, mirroring
// RegistryBlocks/RegistryItems. FLUID fires before BLOCK/ITEM in BuiltInRegistries order, so the
// FLUID_BLOCKS / FLUID_HOLDER_ITEMS lists populated here are consumed by those later events.
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.fluid.BlockLiquidStarlight;
import hellfirepvp.astralsorcery.common.fluid.FluidLiquidStarlight;
import hellfirepvp.astralsorcery.common.fluid.ItemLiquidStarlightBucket;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import hellfirepvp.astralsorcery.common.util.NameUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

import static hellfirepvp.astralsorcery.common.lib.FluidsAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryFluids
 * Created by HellFirePvP
 * Date: 20.09.2019 / 21:53
 */
public class RegistryFluids {

    static final List<Block> FLUID_BLOCKS = new LinkedList<>();
    static final List<Item> FLUID_HOLDER_ITEMS = new LinkedList<>();

    private RegistryFluids() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryFluids::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.FLUID_TYPES, helper -> {
            LIQUID_STARLIGHT_FLUID_TYPE = makeFluidType("liquid_starlight");
            helper.register(AstralSorcery.key("liquid_starlight"), LIQUID_STARLIGHT_FLUID_TYPE);
        });

        event.register(ForgeRegistries.Keys.FLUIDS, helper -> {
            makeProperties();

            LIQUID_STARLIGHT_SOURCE = new FluidLiquidStarlight.Source(LIQUID_STARLIGHT_PROPERTIES);
            LIQUID_STARLIGHT_FLOWING = new FluidLiquidStarlight.Flowing(LIQUID_STARLIGHT_PROPERTIES);

            helper.register(NameUtil.fromClass(LIQUID_STARLIGHT_SOURCE, "Fluid", "Source"), LIQUID_STARLIGHT_SOURCE);
            helper.register(NameUtil.fromClass(LIQUID_STARLIGHT_FLOWING, "Fluid", "Source"), LIQUID_STARLIGHT_FLOWING);

            FLUID_BLOCKS.add(BlocksAS.FLUID_LIQUID_STARLIGHT = new BlockLiquidStarlight(() -> LIQUID_STARLIGHT_SOURCE));
            FLUID_HOLDER_ITEMS.add(ItemsAS.BUCKET_LIQUID_STARLIGHT = new ItemLiquidStarlightBucket(() -> LIQUID_STARLIGHT_SOURCE));
        });
    }

    private static void makeProperties() {
        LIQUID_STARLIGHT_PROPERTIES = new ForgeFlowingFluid.Properties(
                () -> LIQUID_STARLIGHT_FLUID_TYPE,
                () -> LIQUID_STARLIGHT_SOURCE,
                () -> LIQUID_STARLIGHT_FLOWING)
                .block(() -> BlocksAS.FLUID_LIQUID_STARLIGHT)
                .bucket(() -> ItemsAS.BUCKET_LIQUID_STARLIGHT);
    }

    private static FluidType makeFluidType(String fluidName) {
        ResourceLocation stillTexture = AstralSorcery.key("fluid/" + fluidName + "_still");
        ResourceLocation flowingTexture = AstralSorcery.key("fluid/" + fluidName + "_flowing");
        FluidType.Properties properties = FluidLiquidStarlight.addAttributes(FluidType.Properties.create());
        return new FluidType(properties) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return stillTexture;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return flowingTexture;
                    }
                });
            }
        };
    }
}
