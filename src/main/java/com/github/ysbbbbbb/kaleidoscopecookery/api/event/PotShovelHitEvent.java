package com.github.ysbbbbbb.kaleidoscopecookery.api.event;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

public abstract class PotShovelHitEvent extends Event {
    private final Level level;
    private final LivingEntity user;
    private final ItemStack shovel;
    private final PotBlockEntity pot;

    public PotShovelHitEvent(Level level, LivingEntity user, ItemStack shovel, PotBlockEntity pot) {
        this.level = level;
        this.user = user;
        this.shovel = shovel;
        this.pot = pot;
    }

    public Level getLevel() {
        return level;
    }

    public LivingEntity getUser() {
        return user;
    }

    public ItemStack getShovel() {
        return shovel;
    }

    public PotBlockEntity getPot() {
        return pot;
    }

    /**
     * 在煎锅被锅铲点击之前触发
     * <p>
     * 可以取消，取消后不会执行煎锅的翻炒逻辑
     */
    @Cancelable
    public static class Pre extends PotShovelHitEvent {
        public Pre(Level level, LivingEntity user, ItemStack shovel, PotBlockEntity pot) {
            super(level, user, shovel, pot);
        }
    }

    /**
     * 在煎锅被锅铲点击之后触发
     */
    public static class Post extends PotShovelHitEvent {
        public Post(Level level, LivingEntity user, ItemStack shovel, PotBlockEntity pot) {
            super(level, user, shovel, pot);
        }
    }
}
