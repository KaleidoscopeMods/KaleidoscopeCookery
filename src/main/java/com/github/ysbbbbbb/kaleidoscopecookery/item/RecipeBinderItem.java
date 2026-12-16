package com.github.ysbbbbbb.kaleidoscopecookery.item;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.client.gui.overlay.RecipeBinderOverlay;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModDataComponents;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.tooltip.RecipeBinderTooltip;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class RecipeBinderItem extends Item {
    public static final ResourceLocation RECIPE_BINDER_STATE_PROPERTY = ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_binder_state");
    public static final int NORMAL = 0;
    public static final int OPEN = 1;
    public static final int SELECTED = 2;

    private static final int MAX_SIZE = 32;

    public RecipeBinderItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    public static float getTexture(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        if (RecipeBinderOverlay.isOpenFor(stack, entity)) {
            return OPEN;
        }
        if (getSelectedIndex(stack) >= 0) {
            return SELECTED;
        }
        return NORMAL;
    }

    public static boolean hasRecipes(ItemStack binder) {
        return binder.has(ModDataComponents.RECIPE_BINDER_RECIPES);
    }

    public static ItemStackHandler getRecipes(ItemStack binder) {
        ItemContainer container = binder.get(ModDataComponents.RECIPE_BINDER_RECIPES);
        if (container != null) {
            return ItemContainer.of(container.items()).items();
        }
        return new ItemStackHandler(MAX_SIZE);
    }

    public static void setRecipes(ItemStack binder, ItemStackHandler items) {
        boolean allEmpty = true;
        for (int i = 0; i < items.getSlots(); i++) {
            if (!items.getStackInSlot(i).isEmpty()) {
                allEmpty = false;
                break;
            }
        }
        if (allEmpty) {
            binder.remove(ModDataComponents.RECIPE_BINDER_RECIPES);
            binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
        } else {
            binder.set(ModDataComponents.RECIPE_BINDER_RECIPES, ItemContainer.of(items));
            Integer selected = binder.get(ModDataComponents.RECIPE_BINDER_SELECTED);
            if (selected != null && (selected < 0 || selected >= items.getSlots() || !canAdd(items.getStackInSlot(selected)))) {
                binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
            }
        }
    }

    public static int getSelectedIndex(ItemStack binder) {
        Integer selected = binder.get(ModDataComponents.RECIPE_BINDER_SELECTED);
        if (selected == null || selected < 0 || selected >= MAX_SIZE) {
            return -1;
        }
        ItemStackHandler items = getRecipes(binder);
        return canAdd(items.getStackInSlot(selected)) ? selected : -1;
    }

    public static void setSelectedIndex(ItemStack binder, int index) {
        if (index < 0 || index >= MAX_SIZE) {
            binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
            return;
        }
        ItemStackHandler items = getRecipes(binder);
        if (canAdd(items.getStackInSlot(index))) {
            binder.set(ModDataComponents.RECIPE_BINDER_SELECTED, index);
        } else {
            binder.remove(ModDataComponents.RECIPE_BINDER_SELECTED);
        }
    }

    public static ItemStack getSelectedRecipeStack(ItemStack binder) {
        int index = getSelectedIndex(binder);
        if (index < 0) {
            return ItemStack.EMPTY;
        }
        return getRecipes(binder).getStackInSlot(index);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack binder = context.getItemInHand();
        ItemStack selectedRecipe = getSelectedRecipeStack(binder);
        if (!selectedRecipe.isEmpty()) {
            InteractionResult result = RecipeItem.useRecipeOn(context, selectedRecipe);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return super.useOn(context);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack binder, Slot slot, ClickAction action, Player player) {
        if (binder.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }
        ItemStack clickItem = slot.getItem();
        if (clickItem.isEmpty()) {
            // 当点击的地方为空，那么取出物品
            removeOne(binder).ifPresent(stack -> {
                this.playRemoveOneSound(player);
                add(binder, slot.safeInsert(stack));
            });
        } else if (clickItem.getItem().canFitInsideContainerItems() && canAdd(clickItem)) {
            // 否则，放入菜谱
            int addCount = add(binder, clickItem, true);
            if (addCount > 0) {
                ItemStack takeout = slot.safeTake(clickItem.getCount(), addCount, player);
                if (!takeout.isEmpty()) {
                    add(binder, takeout);
                }
                this.playInsertSound(player);
            }
        }
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack binder, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (binder.getCount() != 1) {
            return false;
        }
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        if (other.isEmpty()) {
            removeOne(binder).ifPresent(stack -> {
                this.playRemoveOneSound(player);
                access.set(stack);
            });
        } else {
            int added = add(binder, other);
            if (added > 0) {
                this.playInsertSound(player);
                other.shrink(added);
            }
        }
        return true;
    }

    public static boolean canAdd(ItemStack recipe) {
        if (recipe.isEmpty()) {
            return false;
        }
        if (!recipe.is(ModItems.RECIPE_ITEM.get())) {
            return false;
        }
        return RecipeItem.hasRecipe(recipe);
    }

    private static Optional<ItemStack> removeOne(ItemStack binder) {
        if (!hasRecipes(binder)) {
            return Optional.empty();
        }
        ItemStackHandler items = getRecipes(binder);
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack extractItem = items.extractItem(i, items.getSlotLimit(i), false);
            if (!extractItem.isEmpty()) {
                setRecipes(binder, items);
                return Optional.of(extractItem);
            }
        }
        return Optional.empty();
    }

    private static int add(ItemStack binder, ItemStack recipe) {
        return add(binder, recipe, false);
    }

    private static int add(ItemStack binder, ItemStack recipe, boolean simulate) {
        if (recipe.isEmpty() || !recipe.getItem().canFitInsideContainerItems() || !canAdd(recipe)) {
            return 0;
        }
        int totalCount = recipe.getCount();

        ItemStackHandler items = getRecipes(binder);
        ItemStack remaining = ItemHandlerHelper.insertItemStacked(items, recipe, simulate);

        int addCount = totalCount - (remaining.isEmpty() ? 0 : remaining.getCount());
        if (!simulate && addCount > 0) {
            setRecipes(binder, items);
        }
        return addCount;
    }

    private void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (!hasRecipes(stack)) {
            return Optional.empty();
        }
        RecipeBinderTooltip value = new RecipeBinderTooltip(getRecipes(stack), getSelectedIndex(stack));
        return Optional.of(value);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemStack selected = getSelectedRecipeStack(stack);
        if (!selected.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.kaleidoscope_cookery.recipe_binder.selected", selected.getHoverName())
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("tooltip.kaleidoscope_cookery.recipe_binder")
                .withStyle(ChatFormatting.GRAY));
    }

    public record ItemContainer(ItemStackHandler items) {
        public static ItemContainer of(ItemStackHandler items) {
            ItemStackHandler copy = new ItemStackHandler(MAX_SIZE);
            for (int i = 0; i < Math.min(items.getSlots(), copy.getSlots()); i++) {
                copy.setStackInSlot(i, items.getStackInSlot(i).copy());
            }
            return new ItemContainer(copy);
        }

        public static final Codec<ItemContainer> CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(
                list -> {
                    ItemStackHandler handler = new ItemStackHandler(MAX_SIZE);
                    for (int i = 0; i < Math.min(list.size(), handler.getSlots()); i++) {
                        handler.setStackInSlot(i, list.get(i));
                    }
                    return new ItemContainer(handler);
                },
                container -> {
                    ItemStackHandler handler = container.items();
                    List<ItemStack> output = Lists.newArrayList();
                    for (int i = 0; i < handler.getSlots(); i++) {
                        output.add(handler.getStackInSlot(i));
                    }
                    return output;
                }
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainer> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public ItemContainer decode(RegistryFriendlyByteBuf buffer) {
                CompoundTag compoundTag = buffer.readNbt();
                ItemStackHandler handler = new ItemStackHandler(MAX_SIZE);
                if (compoundTag != null) {
                    handler.deserializeNBT(buffer.registryAccess(), compoundTag);
                }
                return new ItemContainer(handler);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, ItemContainer value) {
                CompoundTag compoundTag = value.items().serializeNBT(buffer.registryAccess());
                buffer.writeNbt(compoundTag);
            }
        };
    }
}
