/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.world;

import hellfirepvp.astralsorcery.common.world.marker.MarkerManagerAS;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TemplateStructure
 * Created by HellFirePvP
 * Date: 18.11.2020 / 20:45
 */
public abstract class TemplateStructure extends TemplateStructurePiece {

    private int yOffset = 0;

    // PORT (1.20.1): TemplateStructurePiece loads the template inside its super constructor now, so the
    // template name (formerly the abstract getStructureName()) must be supplied up-front by subclasses.
    public TemplateStructure(StructurePieceType structurePieceType, StructureTemplateManager mgr, ResourceLocation templateName, BlockPos templatePosition) {
        super(structurePieceType, 0, mgr, templateName, templateName.toString(), makePlaceSettings(), templatePosition);
    }

    public TemplateStructure(StructurePieceType structurePieceType, StructureTemplateManager mgr, CompoundTag nbt) {
        super(structurePieceType, nbt, mgr, location -> makePlaceSettings());
    }

    private static StructurePlaceSettings makePlaceSettings() {
        return new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    public <T extends TemplateStructure> T setYOffset(int yOffset) {
        this.yOffset = yOffset;
        return (T) this;
    }

    @Override
    public void postProcess(WorldGenLevel world, StructureManager mgr, ChunkGenerator gen, RandomSource rand, BoundingBox box, ChunkPos chunkPos, BlockPos structCenter) {
        BlockPos original = this.templatePosition;
        this.templatePosition = original.above(this.yOffset);
        try {
            super.postProcess(world, mgr, gen, rand, box.moved(0, this.yOffset, 0), chunkPos, structCenter.above(this.yOffset));
        } finally {
            this.templatePosition = original;
        }
    }

    @Override
    protected void handleDataMarker(String function, BlockPos pos, ServerLevelAccessor worldIn, RandomSource rand, BoundingBox sbb) {
        if (sbb.isInside(pos)) {
            MarkerManagerAS.handleMarker(function, pos, worldIn, rand, this.boundingBox);
        }
    }
}
