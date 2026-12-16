package com.github.ysbbbbbb.kaleidoscopecookery.client.gui.overlay;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSounds;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.github.ysbbbbbb.kaleidoscopecookery.network.message.RecipeBinderSelectMessage;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;
import java.util.List;

public class RecipeBinderOverlay implements LayeredDraw.Layer {
    private static final ResourceLocation CARD_TEXTURE = ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "textures/gui/recipe_binder_card.png");
    private static final ResourceLocation TEXT_BG_TEXTURE = ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "textures/gui/recipe_binder_text_bg.png");

    private static final int MAX_VISIBLE = 7;
    private static final int TEXTURE_SIZE = 32;
    private static final float CARD_SCALE = 1.5F;
    private static final float CARD_STEP = 34.0F;
    private static final float SELECTED_LIFT = 12.0F;
    private static final int TEXT_COLOR = 0x4A3728;

    private static boolean OPEN = false;
    private static int TRACKED_HOTBAR_SLOT = -1;
    private static List<RecipeEntry> ENTRIES = Lists.newArrayList();
    private static int CURSOR = 0;
    private static int WINDOW_START = 0;

    private static float OPEN_PROGRESS = 0.0F;
    private static float PREV_OPEN_PROGRESS = 0.0F;
    private static float[] CARD_LIFT = new float[0];
    private static float[] PREV_CARD_LIFT = new float[0];

    public static boolean isOpen() {
        return OPEN;
    }

    public static boolean isOpenFor(ItemStack stack, @Nullable LivingEntity entity) {
        if (!OPEN) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || entity != mc.player) {
            return false;
        }
        return stack == mc.player.getMainHandItem();
    }

    public static boolean open(LocalPlayer player, ItemStack binder) {
        List<RecipeEntry> list = collectEntries(binder);
        if (list.isEmpty()) {
            return false;
        }
        ENTRIES = list;
        TRACKED_HOTBAR_SLOT = player.getInventory().selected;

        int selectedSlot = RecipeBinderItem.getSelectedIndex(binder);
        CURSOR = 0;
        for (int i = 0; i < ENTRIES.size(); i++) {
            if (ENTRIES.get(i).slotIndex() == selectedSlot) {
                CURSOR = i;
                break;
            }
        }

        if (ENTRIES.size() <= MAX_VISIBLE) {
            WINDOW_START = 0;
        } else {
            WINDOW_START = Mth.clamp(CURSOR - MAX_VISIBLE / 2, 0, ENTRIES.size() - MAX_VISIBLE);
        }

        OPEN_PROGRESS = 0.0F;
        PREV_OPEN_PROGRESS = 0.0F;
        CARD_LIFT = new float[ENTRIES.size()];
        PREV_CARD_LIFT = new float[ENTRIES.size()];
        CARD_LIFT[CURSOR] = 1.0F;
        PREV_CARD_LIFT[CURSOR] = 1.0F;
        OPEN = true;

        player.playSound(ModSounds.ITEM_RECIPE_BINDER_OPEN.get(), 1.0F, 1.0F);
        return true;
    }

    public static void scroll(LocalPlayer player, int direction) {
        if (!OPEN || ENTRIES.size() <= 1) {
            return;
        }
        int next = Mth.clamp(CURSOR + direction, 0, ENTRIES.size() - 1);
        if (next != CURSOR) {
            CURSOR = next;
            if (ENTRIES.size() > MAX_VISIBLE) {
                if (CURSOR < WINDOW_START) {
                    WINDOW_START = CURSOR;
                } else if (CURSOR >= WINDOW_START + MAX_VISIBLE) {
                    WINDOW_START = CURSOR - MAX_VISIBLE + 1;
                }
            }
            player.playSound(ModSounds.ITEM_RECIPE_BINDER_FLIP.get(), 1.0F, 0.95F + player.level().getRandom().nextFloat() * 0.1F);
        }
    }

    public static void confirmAndClose(LocalPlayer player) {
        if (!OPEN) {
            return;
        }
        if (CURSOR >= 0 && CURSOR < ENTRIES.size()) {
            int slotIndex = ENTRIES.get(CURSOR).slotIndex();
            ItemStack mainHand = player.getMainHandItem();
            if (mainHand.is(ModItems.RECIPE_BINDER.get())) {
                RecipeBinderItem.setSelectedIndex(mainHand, slotIndex);
                PacketDistributor.sendToServer(new RecipeBinderSelectMessage(slotIndex));
            }
        }
        close(player, true);
    }

    public static void close(@Nullable LocalPlayer player, boolean playSound) {
        if (!OPEN) {
            return;
        }
        OPEN = false;
        TRACKED_HOTBAR_SLOT = -1;
        ENTRIES.clear();
        CURSOR = 0;
        WINDOW_START = 0;
        OPEN_PROGRESS = 0.0F;
        PREV_OPEN_PROGRESS = 0.0F;
        CARD_LIFT = new float[0];
        PREV_CARD_LIFT = new float[0];
        if (playSound && player != null) {
            player.playSound(ModSounds.ITEM_RECIPE_BINDER_CLOSE.get(), 1.0F, 1.0F);
        }
    }

    public static void tick() {
        if (!OPEN) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) {
            close(player, false);
            return;
        }
        if (player.getInventory().selected != TRACKED_HOTBAR_SLOT) {
            close(player, false);
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.is(ModItems.RECIPE_BINDER.get()) || !RecipeBinderItem.hasRecipes(mainHand)) {
            close(player, false);
            return;
        }

        PREV_OPEN_PROGRESS = OPEN_PROGRESS;
        OPEN_PROGRESS = Math.min(1.0F, OPEN_PROGRESS + 0.25F);

        for (int i = 0; i < CARD_LIFT.length; i++) {
            PREV_CARD_LIFT[i] = CARD_LIFT[i];
            float target = (i == CURSOR) ? 1.0F : 0.0F;
            CARD_LIFT[i] += (target - CARD_LIFT[i]) * 0.45F;
            if (Math.abs(target - CARD_LIFT[i]) < 0.01F) {
                CARD_LIFT[i] = target;
            }
        }
    }

    private static List<RecipeEntry> collectEntries(ItemStack binder) {
        List<RecipeEntry> list = Lists.newArrayList();
        ItemStackHandler handler = RecipeBinderItem.getRecipes(binder);
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            RecipeItem.RecipeRecord record = RecipeItem.getRecipe(stack);
            if (record != null && !record.output().isEmpty()) {
                list.add(new RecipeEntry(i, stack, record));
            }
        }
        return list;
    }

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        if (!OPEN || ENTRIES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float anim = Mth.lerp(partialTick, PREV_OPEN_PROGRESS, OPEN_PROGRESS);
        float ease = 1.0F - (1.0F - anim) * (1.0F - anim) * (1.0F - anim);
        float slideOffsetY = (1.0F - ease) * 36.0F;
        float spreadFactor = 0.35F + 0.65F * ease;

        int total = ENTRIES.size();
        int visibleCount = Math.min(total, MAX_VISIBLE);
        int maxStart = Math.max(0, total - visibleCount);
        WINDOW_START = Mth.clamp(WINDOW_START, 0, maxStart);

        // 卡片保持固定位置，光标从左往右依次凸起；到达首尾时固定凸起首尾
        int[] visibleIndices = new int[visibleCount];
        for (int i = 0; i < visibleCount; i++) {
            visibleIndices[i] = WINDOW_START + i;
        }

        float centerX = screenWidth / 2.0F;
        float cardRenderSize = TEXTURE_SIZE * CARD_SCALE;
        float baseY = screenHeight - 56.0F - cardRenderSize + slideOffsetY;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int selectedVisualSlot = -1;
        // 先绘制所有未选中的卡片
        for (int v = 0; v < visibleCount; v++) {
            int entryIdx = visibleIndices[v];
            if (entryIdx == CURSOR) {
                selectedVisualSlot = v;
                continue;
            }
            float rel = v - (visibleCount - 1) / 2.0F;
            float cardCenterX = centerX + rel * CARD_STEP * spreadFactor;
            float lift = getSmoothLift(entryIdx, partialTick);
            renderCard(guiGraphics, ENTRIES.get(entryIdx), cardCenterX, baseY - lift * SELECTED_LIFT, false);
        }

        // 最后绘制选中的卡片，确保在最上层
        if (selectedVisualSlot >= 0) {
            float rel = selectedVisualSlot - (visibleCount - 1) / 2.0F;
            float cardCenterX = centerX + rel * CARD_STEP * spreadFactor;
            float lift = getSmoothLift(CURSOR, partialTick);
            float selectedCardY = baseY - lift * SELECTED_LIFT;
            RecipeEntry selectedEntry = ENTRIES.get(CURSOR);
            renderCard(guiGraphics, selectedEntry, cardCenterX, selectedCardY, true);

            // 在选中卡片上方绘制文字背景和菜谱名称
            renderSelectedLabel(guiGraphics, mc.font, selectedEntry, cardCenterX, selectedCardY - 4.0F, total);
        }

        RenderSystem.disableBlend();
    }

    private float getSmoothLift(int entryIdx, float partialTick) {
        if (entryIdx < 0 || entryIdx >= CARD_LIFT.length) {
            return 0.0F;
        }
        return Mth.lerp(partialTick, PREV_CARD_LIFT[entryIdx], CARD_LIFT[entryIdx]);
    }

    private void renderCard(GuiGraphics guiGraphics, RecipeEntry entry, float cardCenterX, float cardTopY, boolean selected) {
        float cardSize = TEXTURE_SIZE * CARD_SCALE;
        float leftX = cardCenterX - cardSize / 2.0F;

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(leftX, cardTopY, selected ? 50.0F : 0.0F);
        poseStack.scale(CARD_SCALE, CARD_SCALE, 1.0F);

        if (!selected) {
            RenderSystem.setShaderColor(0.88F, 0.86F, 0.82F, 1.0F);
        } else {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        guiGraphics.blit(CARD_TEXTURE, 0, 0, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        // 成品菜图标放置在 32x32 贴图的红框位置 (x=8, y=6)
        guiGraphics.renderFakeItem(entry.record().output(), 8, 6);

        poseStack.popPose();
    }

    private void renderSelectedLabel(GuiGraphics guiGraphics, Font font, RecipeEntry entry, float anchorCenterX, float bottomY, int total) {
        Component name = entry.recipeStack().getHoverName();

        Component text;
        if (total > 1) {
            MutableComponent index = Component.literal("(%d/%d)".formatted(CURSOR + 1, total));
            text = Component.literal("")
                    .append(name)
                    .append(StringUtils.SPACE)
                    .append(index);
        } else {
            text = name;
        }

        int textWidth = font.width(text);
        int padX = 6;
        int padY = 4;
        int boxWidth = Math.max(24, textWidth + padX * 2);
        int boxHeight = font.lineHeight + padY * 2;
        int boxX = Math.round(anchorCenterX - boxWidth / 2.0F);
        int boxY = Math.round(bottomY - boxHeight);

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 200.0F);

        drawNineSlice(guiGraphics, TEXT_BG_TEXTURE, boxX, boxY, boxWidth, boxHeight, 4, TEXTURE_SIZE, TEXTURE_SIZE);
        guiGraphics.drawString(font, text, boxX + padX, boxY + padY + 1, TEXT_COLOR, false);

        poseStack.popPose();
    }

    private static void drawNineSlice(
            GuiGraphics guiGraphics, ResourceLocation texture,
            int x, int y, int width, int height,
            int border, int texW, int texH
    ) {
        int innerW = Math.max(0, width - border * 2);
        int innerH = Math.max(0, height - border * 2);
        int srcInnerW = texW - border * 2;
        int srcInnerH = texH - border * 2;

        // 四个角
        guiGraphics.blit(texture, x, y, border, border, 0, 0, border, border, texW, texH);
        guiGraphics.blit(texture, x + width - border, y, border, border, texW - border, 0, border, border, texW, texH);
        guiGraphics.blit(texture, x, y + height - border, border, border, 0, texH - border, border, border, texW, texH);
        guiGraphics.blit(texture, x + width - border, y + height - border, border, border, texW - border, texH - border, border, border, texW, texH);

        // 四条边与中心
        if (innerW > 0) {
            guiGraphics.blit(texture, x + border, y, innerW, border, border, 0, srcInnerW, border, texW, texH);
            guiGraphics.blit(texture, x + border, y + height - border, innerW, border, border, texH - border, srcInnerW, border, texW, texH);
        }
        if (innerH > 0) {
            guiGraphics.blit(texture, x, y + border, border, innerH, 0, border, border, srcInnerH, texW, texH);
            guiGraphics.blit(texture, x + width - border, y + border, border, innerH, texW - border, border, border, srcInnerH, texW, texH);
        }
        if (innerW > 0 && innerH > 0) {
            guiGraphics.blit(texture, x + border, y + border, innerW, innerH, border, border, srcInnerW, srcInnerH, texW, texH);
        }
    }

    private record RecipeEntry(int slotIndex, ItemStack recipeStack, RecipeItem.RecipeRecord record) {
    }
}
