package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.RedLanternStringAnchorBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.util.LanternStringCurve;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class RedLanternStringAnchorBlockEntity extends BaseBlockEntity {
    private static final String OUTGOING_TAG = "Outgoing";
    private static final String INCOMING_TAG = "Incoming";
    private static final String TARGET_TAG = "Target";
    private static final String LIT_BLOCKS_TAG = "LitBlocks";

    // 因为可能存在一个节点连接多个灯串的情况，故使用 List 存储
    private final List<OutgoingConnection> outgoing = Lists.newArrayList();
    private final List<BlockPos> incoming = Lists.newArrayList();

    private boolean removing = false;

    public RedLanternStringAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.RED_LANTERN_STRING_ANCHOR_BE.get(), pos, state);
    }

    public Direction getFacing() {
        BlockState state = this.getBlockState();
        if (state.hasProperty(RedLanternStringAnchorBlock.FACING)) {
            return state.getValue(RedLanternStringAnchorBlock.FACING);
        }
        return Direction.NORTH;
    }

    public Vec3 getAttachOffset() {
        return RedLanternStringAnchorBlock.getAttachOffset(this.getFacing());
    }

    public Vec3 getWorldAttachPoint() {
        return RedLanternStringAnchorBlock.getWorldAttachPoint(this.worldPosition, this.getFacing());
    }

    public List<OutgoingConnection> getOutgoing() {
        return this.outgoing;
    }

    public boolean hasConnectionWith(BlockPos otherPos) {
        for (OutgoingConnection conn : this.outgoing) {
            if (conn.targetPos.equals(otherPos)) {
                return true;
            }
        }
        return this.incoming.contains(otherPos);
    }

    public boolean hasNoConnections() {
        return this.outgoing.isEmpty() && this.incoming.isEmpty();
    }

    /**
     * 在起点添加一条指向 targetPos 的连接，并在沿途放置隐形光源。
     */
    public boolean addOutgoing(BlockPos targetPos) {
        if (this.level == null || this.hasConnectionWith(targetPos)) {
            return false;
        }
        OutgoingConnection conn = new OutgoingConnection(targetPos);
        this.outgoing.add(conn);
        if (!this.level.isClientSide) {
            this.placeLightsForConnection(conn);
        }
        this.refresh();
        return true;
    }

    /**
     * 在终点登记来自 originPos 的连接引用。
     */
    public void addIncoming(BlockPos originPos) {
        if (!this.incoming.contains(originPos)) {
            this.incoming.add(originPos);
            this.refresh();
        }
    }

    /**
     * 移除一条 outgoing 连接，清理沿途光源并按需掉落灯笼串物品。
     */
    public void removeOutgoing(BlockPos targetPos, boolean dropItem) {
        Iterator<OutgoingConnection> it = this.outgoing.iterator();
        boolean removed = false;
        while (it.hasNext()) {
            OutgoingConnection conn = it.next();
            if (conn.targetPos.equals(targetPos)) {
                it.remove();
                this.clearLights(conn);
                if (dropItem && this.level != null && !this.level.isClientSide) {
                    this.dropLanternString(this.level, this.worldPosition);
                }
                removed = true;
                break;
            }
        }
        if (removed) {
            if (this.level != null && !this.level.isClientSide && !this.removing && this.hasNoConnections()) {
                this.level.removeBlock(this.worldPosition, false);
            } else {
                this.refresh();
            }
        }
    }

    /**
     * 移除一条 incoming 引用；若本锚点已无任何连接则自动移除本方块。
     */
    public void removeIncoming(BlockPos originPos) {
        if (this.incoming.remove(originPos)) {
            if (this.level != null && !this.level.isClientSide && !this.removing && this.hasNoConnections()) {
                this.level.removeBlock(this.worldPosition, false);
            } else {
                this.refresh();
            }
        }
    }

    /**
     * 当本锚点被破坏或附着方块消失时调用：断开所有关联连接、清理光源并掉落物品。
     */
    public void onAnchorRemoved() {
        if (this.removing || this.level == null || this.level.isClientSide) {
            return;
        }
        this.removing = true;

        List<OutgoingConnection> outgoingCopy = Lists.newArrayList(this.outgoing);
        this.outgoing.clear();
        for (OutgoingConnection conn : outgoingCopy) {
            this.clearLights(conn);
            if (this.level.isLoaded(conn.targetPos) && this.level.getBlockEntity(conn.targetPos) instanceof RedLanternStringAnchorBlockEntity target) {
                target.removeIncoming(this.worldPosition);
            }
            this.dropLanternString(this.level, this.worldPosition);
        }

        List<BlockPos> incomingCopy = Lists.newArrayList(this.incoming);
        this.incoming.clear();
        for (BlockPos originPos : incomingCopy) {
            if (this.level.isLoaded(originPos) && this.level.getBlockEntity(originPos) instanceof RedLanternStringAnchorBlockEntity origin) {
                origin.removeOutgoing(this.worldPosition, false);
                this.dropLanternString(this.level, this.worldPosition);
            }
        }
    }

    private void dropLanternString(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                new ItemStack(ModItems.RED_LANTERN_STRING.get()));
    }

    private void placeLightsForConnection(OutgoingConnection conn) {
        if (this.level == null || this.level.isClientSide) {
            return;
        }

        Vec3 start = this.getWorldAttachPoint();
        Vec3 end = getTargetWorldAttachPoint(this.level, conn.targetPos);
        LanternStringCurve curve = LanternStringCurve.build(end.subtract(start));

        for (Vec3 localPos : curve.getLanternPositions()) {
            BlockPos lightPos = BlockPos.containing(start.add(localPos));
            if (this.level.isLoaded(lightPos)
                && this.level.isEmptyBlock(lightPos)
                && this.level.getBrightness(LightLayer.BLOCK, lightPos) < 14
            ) {
                this.level.setBlock(lightPos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14), Block.UPDATE_CLIENTS);
                conn.litBlocks.add(lightPos);
            }
        }
    }

    private void clearLights(OutgoingConnection conn) {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        for (BlockPos lightPos : conn.litBlocks) {
            if (this.level.isLoaded(lightPos) && this.level.getBlockState(lightPos).is(Blocks.LIGHT)) {
                this.level.removeBlock(lightPos, false);
            }
        }
        conn.litBlocks.clear();
    }

    public static Vec3 getTargetWorldAttachPoint(Level level, BlockPos targetPos) {
        if (level.isLoaded(targetPos) && level.getBlockEntity(targetPos) instanceof RedLanternStringAnchorBlockEntity targetAnchor) {
            return targetAnchor.getWorldAttachPoint();
        }
        return Vec3.atCenterOf(targetPos);
    }

    public AABB getRenderBoundingBox() {
        AABB box = new AABB(this.worldPosition);
        if (this.level == null || this.outgoing.isEmpty()) {
            return box.inflate(1.0);
        }
        Vec3 start = this.getWorldAttachPoint();
        for (OutgoingConnection conn : this.outgoing) {
            LanternStringCurve curve = conn.getOrComputeCurve(this.level, start);
            AABB curveBox = curve.getLocalBounds().move(start);
            box = box.minmax(curveBox);
        }
        return box.inflate(1.0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        ListTag outgoingList = new ListTag();
        for (OutgoingConnection conn : this.outgoing) {
            outgoingList.add(conn.save());
        }
        tag.put(OUTGOING_TAG, outgoingList);

        ListTag incomingList = new ListTag();
        for (BlockPos pos : this.incoming) {
            incomingList.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put(INCOMING_TAG, incomingList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        this.outgoing.clear();
        ListTag outgoingList = tag.getList(OUTGOING_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < outgoingList.size(); i++) {
            CompoundTag connTag = outgoingList.getCompound(i);
            this.outgoing.add(OutgoingConnection.read(connTag));
        }

        this.incoming.clear();
        ListTag incomingList = tag.getList(INCOMING_TAG, Tag.TAG_INT_ARRAY);
        for (int i = 0; i < incomingList.size(); i++) {
            int[] pos = incomingList.getIntArray(i);
            if (pos.length == 3) {
                this.incoming.add(new BlockPos(pos[0], pos[1], pos[2]));
            }
        }
    }

    public static final class OutgoingConnection {
        private final BlockPos targetPos;
        private final Set<BlockPos> litBlocks = Sets.newHashSet();

        private Vec3 cachedDelta;
        private LanternStringCurve cachedCurve;

        public OutgoingConnection(BlockPos targetPos) {
            this.targetPos = targetPos;
        }

        public static OutgoingConnection read(CompoundTag tag) {
            BlockPos targetPos = NbtUtils.readBlockPos(tag, TARGET_TAG).orElse(BlockPos.ZERO);
            OutgoingConnection conn = new OutgoingConnection(targetPos);

            ListTag litList = tag.getList(LIT_BLOCKS_TAG, Tag.TAG_INT_ARRAY);
            for (int i = 0; i < litList.size(); i++) {
                int[] pos = litList.getIntArray(i);
                if (pos.length == 3) {
                    conn.litBlocks.add(new BlockPos(pos[0], pos[1], pos[2]));
                }
            }
            return conn;
        }

        public CompoundTag save() {
            CompoundTag connTag = new CompoundTag();
            connTag.put(TARGET_TAG, NbtUtils.writeBlockPos(this.targetPos));

            ListTag litList = new ListTag();
            for (BlockPos litPos : this.litBlocks) {
                litList.add(NbtUtils.writeBlockPos(litPos));
            }
            connTag.put(LIT_BLOCKS_TAG, litList);
            return connTag;
        }

        public BlockPos getTargetPos() {
            return this.targetPos;
        }

        public LanternStringCurve getOrComputeCurve(Level level, Vec3 startWorld) {
            Vec3 endWorld = getTargetWorldAttachPoint(level, this.targetPos);
            Vec3 delta = endWorld.subtract(startWorld);
            if (this.cachedCurve == null || this.cachedDelta == null || this.cachedDelta.distanceToSqr(delta) > 1.0E-6) {
                this.cachedDelta = delta;
                this.cachedCurve = LanternStringCurve.build(delta);
            }
            return this.cachedCurve;
        }
    }
}
