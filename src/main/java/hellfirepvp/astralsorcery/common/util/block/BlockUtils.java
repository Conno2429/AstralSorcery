/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.util.block;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.util.BlockDropCaptureAssist;
import hellfirepvp.astralsorcery.common.util.MiscUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.level.BlockEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BlockUtils
 * Created by HellFirePvP
 * Date: 30.05.2019 / 15:50
 */
public class BlockUtils {

    @Nonnull
    public static List<ItemStack> getDrops(ServerLevel world, BlockPos pos, int harvestFortune, net.minecraft.util.RandomSource rand) {
        return getDrops(world, pos, harvestFortune, rand, ItemStack.EMPTY);
    }

    @Nonnull
    public static List<ItemStack> getDrops(ServerLevel world, BlockPos pos, int harvestFortune, net.minecraft.util.RandomSource rand, ItemStack tool) {
        return getDrops(world, pos, world.getBlockState(pos), harvestFortune, rand, tool);
    }

    @Nonnull
    public static List<ItemStack> getDrops(ServerLevel world, BlockPos pos, BlockState state, int harvestFortune, net.minecraft.util.RandomSource rand, ItemStack tool) {
        // PORT (1.20.1): LootContext.Builder -> LootParams.Builder; the explicit random seed is gone
        // (the loot system draws from the level), so `rand` is now unused here.
        net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder(world)
                .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, tool)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, MiscUtils.getTileAt(world, pos, BlockEntity.class, true))
                .withLuck(harvestFortune);
        return state.getDrops(builder);
    }

    @Nonnull
    public static BlockPos getWorldTopPos(BlockPos at) {
        BlockPos it = at;
        while (it.getY() < 320) {
            it = it.above();
        }
        return it;
    }

    public static BlockPos firstSolidDown(BlockGetter world, BlockPos at) {
        BlockState state = world.getBlockState(at);
        while (at.getY() > 0 && !state.blocksMotion() && state.getFluidState().isEmpty()) {
            at = at.below();
            state = world.getBlockState(at);
        }
        return at;
    }

    public static boolean isReplaceable(Level world, BlockPos pos) {
        return isReplaceable(world, pos, world.getBlockState(pos));
    }

    public static boolean isReplaceable(Level world, BlockPos pos, BlockState state) {
        if (world.isEmptyBlock(pos)) {
            return true;
        }
        BlockPlaceContext ctx = TestBlockUseContext.getHandContext(world, null, InteractionHand.MAIN_HAND, pos, Direction.UP);
        return state.canBeReplaced(ctx);
    }

    //Same as Player#getDigSpeed, but without firing an event and not position-based
    public static float getSimpleBreakSpeed(LivingEntity entity, ItemStack tool, BlockState state) {
        float breakSpeed = tool.getDestroySpeed(state);
        if (breakSpeed > 1.0F) {
            float efficiencyLevel = EnchantmentHelper.getBlockEfficiency(entity);
            if (efficiencyLevel > 0 && !tool.isEmpty()) {
                breakSpeed += efficiencyLevel * efficiencyLevel + 1;
            }
        }

        // PORT (1.20.1): EffectUtils.hasMiningSpeedup/getMiningSpeedup (perk mining-speed bonus) not yet
        // in the build cut; restore the speed multiplier with that perk subsystem.

        if (entity.hasEffect(MobEffects.DIG_SLOWDOWN)) {
            float fatigueMultiplier;
            switch (entity.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) {
                case 0:
                    fatigueMultiplier = (float) Math.pow(0.3F, 1);
                    break;
                case 1:
                    fatigueMultiplier = (float) Math.pow(0.3F, 2);
                    break;
                case 2:
                    fatigueMultiplier = (float) Math.pow(0.3F, 3);
                    break;
                case 3:
                default:
                    fatigueMultiplier = (float) Math.pow(0.3F, 4);
            }

            breakSpeed *= fatigueMultiplier;
        }

        if (entity.isEyeInFluid(FluidTags.WATER) && !EnchantmentHelper.hasAquaAffinity(entity)) {
            breakSpeed /= 5.0F;
        }

        if (!entity.onGround()) {
            breakSpeed /= 5.0F;
        }
        return breakSpeed;
    }

    public static boolean isFluidBlock(Level world, BlockPos pos) {
        return isFluidBlock(world.getBlockState(pos));
    }

    public static boolean isFluidBlock(BlockState state) {
        return state == state.getFluidState().createLegacyBlock();
    }

    @Nullable
    public static BlockState getMatchingState(Collection<BlockState> applicableStates, @Nullable BlockState test) {
        for (BlockState state : applicableStates) {
            if (matchStateExact(state, test)) {
                return state;
            }
        }
        return null;
    }

    public static boolean matchStateExact(@Nullable BlockState state, @Nullable BlockState stateToTest) {
        if (state == null) {
            return stateToTest == null;
        } else if (stateToTest == null) {
            return false;
        }

        if (!net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).equals(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(stateToTest.getBlock()))) {
            return false;
        }

        for (Property<?> prop : state.getProperties()) {
            Comparable<?> original = state.getValue(prop);
            try {
                Comparable<?> test = stateToTest.getValue(prop);
                if (!original.equals(test)) {
                    return false;
                }
            } catch (Exception exc) {
                return false;
            }
        }
        return true;
    }

    public static boolean canToolBreakBlockWithoutPlayer(@Nonnull Level world, @Nonnull BlockPos pos, @Nonnull BlockState state, @Nonnull ItemStack stack) {
        // PORT (1.20.1): harvest is fully tag-driven now — ToolType / getHarvestTool / getHarvestLevel were
        // removed. Unbreakable blocks report destroy-speed -1; otherwise a block is harvestable if it does
        // not require a correct tool, or the held stack is the correct tool for it (isCorrectToolForDrops).
        if (state.getDestroySpeed(world, pos) == -1) {
            return false;
        }
        if (!state.requiresCorrectToolForDrops()) {
            return true;
        }
        return !stack.isEmpty() && stack.isCorrectToolForDrops(state);
    }

    public static boolean breakBlockWithPlayer(BlockPos pos, ServerPlayer playerMP) {
        return playerMP.gameMode.destroyBlock(pos);
    }

    //Copied from ForgeHooks.onBlockBreak & PlayerInteractionManager.tryHarvestBlock
    //Duplicate break functionality without a active player.
    //Emulates a FakePlayer - attempts without a player as harvester in case a fakeplayer leads to issues.
    public static boolean breakBlockWithoutPlayer(ServerLevel world, BlockPos pos) {
        return breakBlockWithoutPlayer(world, pos, world.getBlockState(pos), ItemStack.EMPTY, true, false);
    }

    @Deprecated
    public static boolean breakBlockWithoutPlayer(ServerLevel world, BlockPos pos, BlockState stateBroken, ItemStack heldItem, boolean breakBlock, boolean ignoreHarvestRestrictions, boolean playEffects) {
        return breakBlockWithoutPlayer(world, pos, stateBroken, heldItem, breakBlock, ignoreHarvestRestrictions);
    }

    public static boolean breakBlockWithoutPlayer(ServerLevel world, BlockPos pos, BlockState stateBroken, ItemStack heldItem, boolean breakBlock, boolean ignoreHarvestRestrictions) {
        FakePlayer fakePlayer = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft((ServerLevel) world);
        int xp;
        try {
            boolean preCancelEvent = false;
            // PORT (1.20.1): Forge IForgeItem#canPlayerBreakBlockWhileHolding was removed; the pre-cancel
            // gate it provided no longer exists, so breaking proceeds (the BreakEvent below still fires).
            BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(world, pos, stateBroken, fakePlayer);
            event.setCanceled(preCancelEvent);
            MinecraftForge.EVENT_BUS.post(event);

            if (event.isCanceled()) {
                return false;
            }
            xp = event.getExpToDrop();
        } catch (Exception exc) {
            return false;
        }
        if (xp == -1) {
            return false;
        }

        if (heldItem.onBlockStartBreak(pos, fakePlayer)) {
            return false;
        }

        boolean harvestable = true;
        try {
            if (!ignoreHarvestRestrictions) {
                harvestable = stateBroken.canHarvestBlock(world, pos, fakePlayer);
            }
        } catch (Exception exc) {
            return false;
        }

        ItemStack heldCopy = heldItem.isEmpty() ? ItemStack.EMPTY : heldItem.copy();
        try {
            heldCopy.mineBlock(world, stateBroken, pos, fakePlayer);
        } catch (Exception exc) {
            return false;
        }

        boolean wasCapturingStates = world.captureBlockSnapshots;
        List<BlockSnapshot> previousCapturedStates = new ArrayList<>(world.capturedBlockSnapshots);

        world.captureBlockSnapshots = true;
        try {
            if (breakBlock) {
                if (!stateBroken.onDestroyedByPlayer(world, pos, fakePlayer, harvestable, Fluids.EMPTY.defaultFluidState())) {
                    restoreWorldState(world, wasCapturingStates, previousCapturedStates);
                    return false;
                }
            } else {
                stateBroken.getBlock().playerWillDestroy(world, pos, stateBroken, fakePlayer);
            }
        } catch (Exception exc) {
            restoreWorldState(world, wasCapturingStates, previousCapturedStates);
            return false;
        }

        stateBroken.getBlock().destroy(world, pos, stateBroken);

        if (harvestable) {
            try {
                BlockEntity tileentity = MiscUtils.getTileAt(world, pos, BlockEntity.class, true);
                ItemStack harvestStack = heldCopy.isEmpty() ? ItemStack.EMPTY : heldCopy.copy();
                stateBroken.getBlock().playerDestroy(world, fakePlayer, pos, stateBroken, tileentity, harvestStack);
            } catch (Exception exc) {
                restoreWorldState(world, wasCapturingStates, previousCapturedStates);
                return false;
            }
        }

        if (xp > 0) {
            stateBroken.getBlock().popExperience((ServerLevel) world, pos, xp);
        }
        BlockDropCaptureAssist.startCapturing();
        try {
            //Capturing block snapshots is aids. don't try that at home kids.
            world.captureBlockSnapshots = false;
            world.restoringBlockSnapshots = true;
            world.capturedBlockSnapshots.forEach((s) -> s.restore(true));
            world.restoringBlockSnapshots = false;
            world.capturedBlockSnapshots.forEach((s) -> world.setBlockAndUpdate(s.getPos(), Blocks.AIR.defaultBlockState()));
        } finally {
            BlockDropCaptureAssist.getCapturedStacksAndStop(); //Discard

            //Restore previous state
            world.capturedBlockSnapshots.clear();
            world.captureBlockSnapshots = wasCapturingStates;
            world.capturedBlockSnapshots.addAll(previousCapturedStates);
        }
        return true;
    }

    private static void restoreWorldState(Level world, boolean prevCaptureFlag, List<BlockSnapshot> prevSnapshots) {
        world.captureBlockSnapshots = false;

        world.restoringBlockSnapshots = true;
        world.capturedBlockSnapshots.forEach((s) -> s.restore(true));
        world.restoringBlockSnapshots = false;

        world.capturedBlockSnapshots.clear();

        world.captureBlockSnapshots = prevCaptureFlag;
        world.capturedBlockSnapshots.addAll(prevSnapshots);
    }
}
