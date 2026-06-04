/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.world.placement;

import com.mojang.serialization.Codec;
import hellfirepvp.astralsorcery.common.world.placement.config.WorldFilterConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: WorldFilteredPlacement
 * Created by HellFirePvP
 * Date: 20.11.2020 / 15:52
 */
public class WorldFilteredPlacement extends PlacementModifier {

    public static final Codec<WorldFilteredPlacement> CODEC = WorldFilterConfig.CODEC.xmap(WorldFilteredPlacement::new, placement -> placement.config);

    // Registered into BuiltInRegistries.PLACEMENT_MODIFIER_TYPE by RegistryWorldGeneration.
    public static PlacementModifierType<WorldFilteredPlacement> TYPE = () -> CODEC;

    private final WorldFilterConfig config;

    public WorldFilteredPlacement(WorldFilterConfig config) {
        this.config = config;
    }

    public static WorldFilteredPlacement inWorlds(boolean ignoreFilter, List<ResourceKey<Level>> worlds) {
        return inWorlds(() -> ignoreFilter, () -> worlds);
    }

    public static WorldFilteredPlacement inWorlds(Supplier<Boolean> ignoreFilter, Supplier<List<ResourceKey<Level>>> worlds) {
        return new WorldFilteredPlacement(new WorldFilterConfig(ignoreFilter, worlds));
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        if (this.config.generatesIn(context.getLevel())) {
            return Stream.of(pos);
        }
        return Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return TYPE;
    }
}
