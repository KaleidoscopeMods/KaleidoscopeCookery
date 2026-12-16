package com.github.ysbbbbbb.kaleidoscopecookery.client.tooltip;

import com.github.ysbbbbbb.kaleidoscopecookery.inventory.tooltip.RecipeBinderTooltip;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ClientRecipeBinderTooltip implements ClientTooltipComponent {
    private static final int COLUMNS = 8;
    private static final int CELL_SIZE = 20;
    private static final int SELECTED_BORDER_COLOR = 0xFFC0392B;
    private static final int SELECTED_BG_COLOR = 0x33C0392B;

    private final List<Entry> entries = Lists.newArrayList();
    private @Nullable MutableComponent emptyTip = null;

    public ClientRecipeBinderTooltip(RecipeBinderTooltip tooltip) {
        IItemHandler handler = tooltip.handler();
        int selectedSlot = tooltip.selectedSlot();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            RecipeItem.RecipeRecord record = RecipeItem.getRecipe(stack);
            if (record != null && !record.output().isEmpty()) {
                this.entries.add(new Entry(record.output(), i == selectedSlot));
            }
        }
        if (this.entries.isEmpty()) {
            this.emptyTip = Component.translatable("tooltip.kaleidoscope_cookery.item_container.empty");
        }
    }

    @Override
    public int getHeight() {
        if (emptyTip != null) {
            return 10;
        }
        int rows = (entries.size() - 1) / COLUMNS + 1;
        return CELL_SIZE * rows;
    }

    @Override
    public int getWidth(Font font) {
        if (emptyTip != null) {
            return font.width(emptyTip);
        }
        int maxInRow = Math.min(entries.size(), COLUMNS);
        return maxInRow * CELL_SIZE;
    }

    @Override
    public void renderImage(Font font, int pX, int pY, GuiGraphics guiGraphics) {
        if (emptyTip != null) {
            guiGraphics.drawString(font, emptyTip, pX, pY, ChatFormatting.GRAY.getColor());
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            int xOffset = pX + (i % COLUMNS) * CELL_SIZE;
            int yOffset = pY + (i / COLUMNS) * CELL_SIZE;
            if (entry.selected()) {
                guiGraphics.fill(xOffset - 1, yOffset - 1, xOffset + 17, yOffset + 17, SELECTED_BG_COLOR);
                guiGraphics.renderOutline(xOffset - 1, yOffset - 1, 18, 18, SELECTED_BORDER_COLOR);
            }
            guiGraphics.renderFakeItem(entry.output(), xOffset, yOffset);
        }
    }

    private record Entry(ItemStack output, boolean selected) {
    }
}
