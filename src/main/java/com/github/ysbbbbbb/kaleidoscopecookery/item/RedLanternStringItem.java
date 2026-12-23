package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.RedLanternStringAnchorBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.RedLanternStringAnchorBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class RedLanternStringItem extends Item {
    public static final double MAX_DISTANCE = 16.0;

    private static final String MARKER_TAG = "LanternMarker";
    private static final String ANCHOR_POS_TAG = "AnchorPos";
    private static final String CLICKED_POS_TAG = "ClickedPos";
    private static final String FACING_TAG = "Facing";
    private static final String DIMENSION_TAG = "Dimension";

    private static final DustParticleOptions RED_MARKER_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.25F, 0.15F), 1.1F);
    private static final DustParticleOptions GOLD_MARKER_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.82F, 0.25F), 0.9F);

    public RedLanternStringItem() {
        super(new Item.Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos clickedPos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        BlockState clickedState = level.getBlockState(clickedPos);
        BlockPos targetAnchorPos;
        Direction targetFacing;
        if (clickedState.is(ModBlocks.RED_LANTERN_STRING_ANCHOR.get())) {
            // 可以多个灯串用一个节点
            targetAnchorPos = clickedPos;
            targetFacing = clickedState.getValue(RedLanternStringAnchorBlock.FACING);
        } else {
            targetAnchorPos = clickedPos.relative(clickedFace);
            targetFacing = clickedFace;

            if (!canPlaceAnchorAt(level, targetAnchorPos, targetFacing)) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.cannot_place"), true);
                }
                return InteractionResult.FAIL;
            }
        }

        String currentDim = level.dimension().location().toString();
        CompoundTag marker = getMarkerTag(stack);

        // 第一次点击：记录标记点
        if (marker == null || !currentDim.equals(marker.getString(DIMENSION_TAG))) {
            if (!level.isClientSide) {
                setMarker(stack, targetAnchorPos, clickedPos, targetFacing, currentDim);
                player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.click_other"), true);
                level.playSound(null, targetAnchorPos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 第二次点击：校验距离并连接
        BlockPos firstAnchorPos = NbtUtils.readBlockPos(marker.getCompound(ANCHOR_POS_TAG));
        BlockPos firstClickedPos = NbtUtils.readBlockPos(marker.getCompound(CLICKED_POS_TAG));
        Direction firstFacing = Direction.from3DDataValue(marker.getInt(FACING_TAG));

        // 点击同一个方块位置或距离过近
        if (clickedPos.equals(firstClickedPos)
            || targetAnchorPos.equals(firstAnchorPos)
            || firstAnchorPos.distSqr(targetAnchorPos) < 1.0
        ) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.too_close"), true);
            }
            return InteractionResult.FAIL;
        }

        // 超过最大连接距离
        double dist = Math.sqrt(firstAnchorPos.distSqr(targetAnchorPos));
        if (dist > MAX_DISTANCE) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.too_far"), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            // 校验第一个点现在依然有效
            boolean firstExists = level.getBlockState(firstAnchorPos).is(ModBlocks.RED_LANTERN_STRING_ANCHOR.get());

            // 首次放置，但是位置不可用
            if (!firstExists && !canPlaceAnchorAt(level, firstAnchorPos, firstFacing)) {
                clearMarker(stack);
                player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.cannot_place"), true);
                return InteractionResult.FAIL;
            }

            // 首次放置
            if (!firstExists) {
                BlockState firstState = ModBlocks.RED_LANTERN_STRING_ANCHOR.get()
                        .defaultBlockState()
                        .setValue(RedLanternStringAnchorBlock.FACING, firstFacing);
                level.setBlock(firstAnchorPos, firstState, Block.UPDATE_ALL);
            }

            // 第二个点放置（前面已经检查过放置条件了）
            boolean secondExists = level.getBlockState(targetAnchorPos).is(ModBlocks.RED_LANTERN_STRING_ANCHOR.get());
            if (!secondExists) {
                BlockState secondState = ModBlocks.RED_LANTERN_STRING_ANCHOR.get()
                        .defaultBlockState()
                        .setValue(RedLanternStringAnchorBlock.FACING, targetFacing);
                level.setBlock(targetAnchorPos, secondState, Block.UPDATE_ALL);
            }

            // 都存在，开始构建灯串
            if (level.getBlockEntity(firstAnchorPos) instanceof RedLanternStringAnchorBlockEntity firstBe
                && level.getBlockEntity(targetAnchorPos) instanceof RedLanternStringAnchorBlockEntity secondBe) {
                // 距离过近
                if (firstBe.hasConnectionWith(targetAnchorPos)) {
                    clearMarker(stack);
                    player.displayClientMessage(Component.translatable("message.kaleidoscope_cookery.lantern_string.too_close"), true);
                    return InteractionResult.FAIL;
                }

                firstBe.addOutgoing(targetAnchorPos);
                secondBe.addIncoming(firstAnchorPos);

                clearMarker(stack);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, targetAnchorPos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!(entity instanceof Player player)) {
            return;
        }
        CompoundTag marker = getMarkerTag(stack);
        if (marker == null) {
            return;
        }

        boolean holding = isSelected || player.getOffhandItem() == stack;
        String currentDim = level.dimension().location().toString();
        if (!holding || !currentDim.equals(marker.getString(DIMENSION_TAG))) {
            clearMarker(stack);
            return;
        }

        BlockPos anchorPos = NbtUtils.readBlockPos(marker.getCompound(ANCHOR_POS_TAG));
        Direction facing = Direction.from3DDataValue(marker.getInt(FACING_TAG));

        // 如果标记点太远或所附着方块已失效，自动清除
        if (!level.isClientSide) {
            if (player.distanceToSqr(Vec3.atCenterOf(anchorPos)) > (MAX_DISTANCE + 8.0) * (MAX_DISTANCE + 8.0)) {
                clearMarker(stack);
                return;
            }
            boolean validAnchor = level.getBlockState(anchorPos).is(ModBlocks.RED_LANTERN_STRING_ANCHOR.get())
                                  || canPlaceAnchorAt(level, anchorPos, facing);
            if (!validAnchor) {
                clearMarker(stack);
            }
            return;
        }

        // 在标记点附近生成粒子团
        Vec3 center = RedLanternStringAnchorBlock.getWorldAttachPoint(anchorPos, facing);
        RandomSource random = level.getRandom();
        double ox = (random.nextDouble() - 0.5) * 1.5;
        double oy = (random.nextDouble() - 0.5) * 1.5;
        double oz = (random.nextDouble() - 0.5) * 1.5;
        DustParticleOptions dust = random.nextBoolean() ? RED_MARKER_DUST : GOLD_MARKER_DUST;
        level.addParticle(dust, center.x + ox, center.y + oy, center.z + oz, 0.0, 0.01, 0.0);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    private static boolean canPlaceAnchorAt(Level level, BlockPos anchorPos, Direction facing) {
        BlockState existing = level.getBlockState(anchorPos);
        if (!existing.isAir() && !existing.canBeReplaced()) {
            return false;
        }
        BlockState candidate = ModBlocks.RED_LANTERN_STRING_ANCHOR.get()
                .defaultBlockState()
                .setValue(RedLanternStringAnchorBlock.FACING, facing);
        return candidate.canSurvive(level, anchorPos);
    }

    @Nullable
    private static CompoundTag getMarkerTag(ItemStack stack) {
        return stack.getTagElement(MARKER_TAG);
    }

    private static void setMarker(ItemStack stack, BlockPos anchorPos, BlockPos clickedPos, Direction facing, String dimension) {
        CompoundTag marker = new CompoundTag();
        marker.put(ANCHOR_POS_TAG, NbtUtils.writeBlockPos(anchorPos));
        marker.put(CLICKED_POS_TAG, NbtUtils.writeBlockPos(clickedPos));
        marker.putInt(FACING_TAG, facing.get3DDataValue());
        marker.putString(DIMENSION_TAG, dimension);
        stack.getOrCreateTag().put(MARKER_TAG, marker);
    }

    private static void clearMarker(ItemStack stack) {
        stack.removeTagKey(MARKER_TAG);
    }
}
