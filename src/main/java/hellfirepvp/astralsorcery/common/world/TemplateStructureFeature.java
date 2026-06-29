/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import hellfirepvp.astralsorcery.common.lib.WorldGenerationAS;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TemplateStructureFeature
 * Created by HellFirePvP
 * Date: 18.11.2020 / 21:22
 *
 * PORT (1.20.1): now a single data-driven {@link Structure} (codec carries the template name + y offset),
 * replacing the 1.16 {@code Structure<NoFeatureConfig>} + {@code IStartFactory}/{@code StructureStart} flow and
 * the per-shrine subclasses. The three shrines are now distinct datapack {@code structure} entries differing
 * only by template / y offset / biomes.
 */
public class TemplateStructureFeature extends Structure {

    public static final Codec<TemplateStructureFeature> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    settingsCodec(instance),
                    ResourceLocation.CODEC.fieldOf("template").forGetter(s -> s.templateName),
                    Codec.INT.optionalFieldOf("y_offset", 0).forGetter(s -> s.yOffset)
            ).apply(instance, TemplateStructureFeature::new));

    private final ResourceLocation templateName;
    private final int yOffset;

    public TemplateStructureFeature(StructureSettings settings, ResourceLocation templateName, int yOffset) {
        super(settings);
        this.templateName = templateName;
        this.yOffset = yOffset;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int x = chunkPos.getMiddleBlockX();
        int z = chunkPos.getMiddleBlockZ();
        int y = context.chunkGenerator().getFirstOccupiedHeight(
                x, z, Heightmap.Types.MOTION_BLOCKING, context.heightAccessor(), context.randomState());
        BlockPos pos = new BlockPos(x, y + this.yOffset, z);
        return Optional.of(new GenerationStub(pos, builder -> builder.addPiece(
                new TemplateStructure(WorldGenerationAS.Structures.TEMPLATE_PIECE,
                        context.structureTemplateManager(), this.templateName, pos))));
    }

    @Override
    public StructureType<?> type() {
        return WorldGenerationAS.Structures.STRUCTURE_TYPE_TEMPLATE;
    }
}
