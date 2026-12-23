package com.github.ysbbbbbb.kaleidoscopecookery.api.event;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import org.jetbrains.annotations.Nullable;

public abstract class ChoppingBoardCutEvent extends Event {
    private final Level level;
    private final @Nullable LivingEntity user;
    private final ItemStack cutterItem;
    private final ChoppingBoardBlockEntity choppingBoard;

    public ChoppingBoardCutEvent(Level level, @Nullable LivingEntity user, ItemStack cutterItem, ChoppingBoardBlockEntity choppingBoard) {
        this.level = level;
        this.user = user;
        this.cutterItem = cutterItem;
        this.choppingBoard = choppingBoard;
    }

    public Level getLevel() {
        return level;
    }

    /**
     * 因为可能存在其他模组自动化切菜，故 user 可能为空
     */
    @Nullable
    public LivingEntity getUser() {
        return user;
    }

    public ItemStack getCutterItem() {
        return cutterItem;
    }

    public ChoppingBoardBlockEntity getChoppingBoard() {
        return choppingBoard;
    }

    /**
     * 在砧板每次切菜之前触发
     * <p>
     * 可以取消，取消后不会执行本次切菜逻辑
     */
    @Cancelable
    public static class Pre extends ChoppingBoardCutEvent {
        public Pre(Level level, @Nullable LivingEntity user, ItemStack cutterItem, ChoppingBoardBlockEntity choppingBoard) {
            super(level, user, cutterItem, choppingBoard);
        }
    }

    /**
     * 在砧板每次切菜之后触发
     */
    public static class Post extends ChoppingBoardCutEvent {
        public Post(Level level, @Nullable LivingEntity user, ItemStack cutterItem, ChoppingBoardBlockEntity choppingBoard) {
            super(level, user, cutterItem, choppingBoard);
        }
    }
}
