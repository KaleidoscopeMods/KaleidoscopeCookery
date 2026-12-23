package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.UUID;

/**
 * 大力神火腿棒：手持减速、攻击附带击退+8与重锤音效（8s 冷却），放置后可右键进食
 */
public class HerculesHamBatItem extends WithTooltipsBlockItem {
    private static final UUID MAINHAND_SPEED_MODIFIER_UUID = UUID.fromString("8a2b1c4d-5e6f-47a8-9b0c-1d2e3f4a5b6c");
    private static final UUID OFFHAND_SPEED_MODIFIER_UUID = UUID.fromString("7b3c2d5e-6f7a-48b9-ac1d-2e3f4a5b6c7d");

    private static final int COOLDOWN_TICKS = 8 * 20;
    private static final float SATURATION_COST = 5.0F;
    private static final int FOOD_COST = 5;
    private static final double KNOCKBACK_STRENGTH = 8 * 0.5; // 击退 +8
    private static final double MOVEMENT_SPEED_PENALTY = -0.3;

    private final Multimap<Attribute, AttributeModifier> mainHandModifiers;
    private final Multimap<Attribute, AttributeModifier> offHandModifiers;

    public HerculesHamBatItem(Block block, String name) {
        super(block, new Properties().stacksTo(1), name);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> mainBuilder = ImmutableMultimap.builder();
        mainBuilder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                MAINHAND_SPEED_MODIFIER_UUID, "Hercules ham bat speed penalty",
                MOVEMENT_SPEED_PENALTY, AttributeModifier.Operation.MULTIPLY_TOTAL
        ));
        this.mainHandModifiers = mainBuilder.build();

        ImmutableMultimap.Builder<Attribute, AttributeModifier> offBuilder = ImmutableMultimap.builder();
        offBuilder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                OFFHAND_SPEED_MODIFIER_UUID, "Hercules ham bat offhand speed penalty",
                MOVEMENT_SPEED_PENALTY, AttributeModifier.Operation.MULTIPLY_TOTAL
        ));
        this.offHandModifiers = offBuilder.build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            return this.mainHandModifiers;
        }
        if (slot == EquipmentSlot.OFFHAND) {
            return this.offHandModifiers;
        }
        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.getCooldowns().isOnCooldown(this)) {
            Level level = player.level();
            double ratioX = Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD);
            double ratioZ = -Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD);
            target.knockback(KNOCKBACK_STRENGTH, ratioX, ratioZ);
            target.hurtMarked = true;

            // 1.21 才有重锤，此处使用铁砧音效
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.85F);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0F, 0.7F);

            // 消耗 5 饱和度与 5 饱食度
            FoodData foodData = player.getFoodData();
            foodData.setSaturation(Math.max(0.0F, foodData.getSaturationLevel() - SATURATION_COST));
            foodData.setFoodLevel(Math.max(0, foodData.getFoodLevel() - FOOD_COST));

            // 8s 冷却时间
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
