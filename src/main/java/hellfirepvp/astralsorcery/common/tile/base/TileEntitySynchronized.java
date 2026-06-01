/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.tile.base;

import hellfirepvp.astralsorcery.common.util.block.ILocatable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: TileEntitySynchronized
 * Created by HellFirePvP
 * Date: 11.05.2016 / 18:17
 */
public abstract class TileEntitySynchronized extends BlockEntity implements ILocatable {

    protected static final Random rand = new Random();
    protected static final AABB BOX = new AABB(0, 0, 0, 1, 1, 1);

    protected TileEntitySynchronized(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    @Override
    public BlockPos getLocationPos() {
        return this.getBlockPos();
    }

    // PORT (1.20.1): compatibility shims so the (large) body of legacy AS tile code that still calls
    // getWorld()/getPos() resolves against the 1.20 BlockEntity getLevel()/getBlockPos() names.
    public net.minecraft.world.level.Level getWorld() {
        return this.getLevel();
    }

    public BlockPos getPos() {
        return this.getBlockPos();
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        readCustomNBT(nbt);
        readSaveNBT(nbt);
    }

    //Both Network & Chunk-saving
    public void readCustomNBT(CompoundTag compound) {}

    //Only Network-read
    public void readNetNBT(CompoundTag compound) {}

    //Only Chunk-read
    public void readSaveNBT(CompoundTag compound) {}

    @Override
    protected void saveAdditional(CompoundTag compound) {
        super.saveAdditional(compound);
        writeCustomNBT(compound);
        writeSaveNBT(compound);
    }

    //Both Network & Chunk-saving
    public void writeCustomNBT(CompoundTag compound) {}

    //Only Network-write
    public void writeNetNBT(CompoundTag compound) {}

    //Only Chunk-write
    public void writeSaveNBT(CompoundTag compound) {}

    @Override
    public final ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this, be -> {
            CompoundTag compound = new CompoundTag();
            writeCustomNBT(compound);
            writeNetNBT(compound);
            return compound;
        });
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag compound = super.getUpdateTag();
        writeCustomNBT(compound);
        return compound;
    }

    @Override
    public final void onDataPacket(Connection manager, ClientboundBlockEntityDataPacket packet) {
        CompoundTag compound = packet.getTag();
        if (compound != null) {
            readCustomNBT(compound);
            readNetNBT(compound);
        }
        this.onDataReceived();
    }

    @OnlyIn(Dist.CLIENT)
    protected void onDataReceived() {}

    public void markForUpdate() {
        if (getLevel() != null) {
            BlockState thisState = this.getBlockState();
            getLevel().sendBlockUpdated(getBlockPos(), thisState, thisState, 3);
        }
        setChanged();
    }

    public ItemEntity dropItemOnTop(ItemStack stack) {
        Level level = getLevel();
        if (level == null || level.isClientSide()) {
            return null;
        }
        ItemEntity ei = new ItemEntity(level,
                getBlockPos().getX() + 0.5, getBlockPos().getY() + 1.5, getBlockPos().getZ() + 0.5, stack);
        ei.setDeltaMovement(0, 0, 0);
        level.addFreshEntity(ei);
        ei.setPickUpDelay(20);
        return ei;
    }

    public boolean removeSelf() {
        if (this.getLevel().isClientSide()) {
            return false;
        }
        return this.getLevel().setBlockAndUpdate(this.getBlockPos(), Blocks.AIR.defaultBlockState());
    }
}
