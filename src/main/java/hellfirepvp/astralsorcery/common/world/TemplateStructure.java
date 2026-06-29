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
import net.minecraft.world.level.ServerLevelAccessor;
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
 *
 * PORT (1.20.1): now a single concrete template piece (formerly an abstract base with one subclass per shrine).
 * The shrine variant is fully described by the template name carried in NBT and the placement position passed
 * by {@link TemplateStructureFeature}, so the 1.16 per-shrine subclasses are gone. The old yOffset is baked
 * into the placement position up-front (the structure shifts the terrain anchor before constructing the piece),
 * which keeps the bounding box consistent without overriding postProcess.
 */
public class TemplateStructure extends TemplateStructurePiece {

    public TemplateStructure(StructurePieceType structurePieceType, StructureTemplateManager mgr, ResourceLocation templateName, BlockPos templatePosition) {
        super(structurePieceType, 0, mgr, templateName, templateName.toString(), makePlaceSettings(), templatePosition);
    }

    public TemplateStructure(StructurePieceType structurePieceType, CompoundTag nbt, StructureTemplateManager mgr) {
        super(structurePieceType, nbt, mgr, location -> makePlaceSettings());
    }

    private static StructurePlaceSettings makePlaceSettings() {
        return new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void handleDataMarker(String function, BlockPos pos, ServerLevelAccessor worldIn, RandomSource rand, BoundingBox sbb) {
        if (sbb.isInside(pos)) {
            MarkerManagerAS.handleMarker(function, pos, worldIn, rand, this.boundingBox);
        }
    }
}
