/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.world.placement;

import com.mojang.serialization.Codec;
import hellfirepvp.astralsorcery.common.util.MiscUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.material.Fluid;

import java.util.stream.Stream;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RiverbedPlacement
 * Created by HellFirePvP
 * Date: 20.11.2020 / 17:10
 */
public class RiverbedPlacement extends PlacementModifier {

    public static final RiverbedPlacement INSTANCE = new RiverbedPlacement();
    public static final Codec<RiverbedPlacement> CODEC = Codec.unit(() -> INSTANCE);

    // Registered into BuiltInRegistries.PLACEMENT_MODIFIER_TYPE by RegistryWorldGeneration.
    public static PlacementModifierType<RiverbedPlacement> TYPE = () -> CODEC;

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource rand, BlockPos pos) {
        int x = rand.nextInt(16) + pos.getX();
        int z = rand.nextInt(16) + pos.getZ();
        int y = context.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        if (y <= 0) {
            return Stream.of();
        }

        BlockPos floor = new BlockPos(x, y - 4, z);

        boolean foundWater = false;
        for (int yy = 0; yy < 5; yy++) {
            BlockPos check = floor.relative(Direction.UP, yy);
            BlockState state = context.getBlockState(check);
            Fluid f;
            if ((f = MiscUtils.tryGetFuild(state)) != null && f.is(FluidTags.WATER) || state.is(BlockTags.ICE)) {
                foundWater = true;
                floor = check.below();
                break;
            }
        }
        if (foundWater && context.getBlockState(floor).is(BlockTags.SAND)) {
            return Stream.of(floor);
        }
        return Stream.of();
    }

    @Override
    public PlacementModifierType<?> type() {
        return TYPE;
    }
}
