package com.github.ysbbbbbb.kaleidoscopecookery.client.event;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.client.gui.overlay.RecipeBinderOverlay;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = KaleidoscopeCookery.MOD_ID)
public class RecipeBinderClientEvent {
    @SubscribeEvent
    public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }

        // 左键打开、关闭界面
        if (event.isAttack()) {
            // 关闭选取界面
            if (RecipeBinderOverlay.isOpen()) {
                RecipeBinderOverlay.confirmAndClose(player);
                event.setCanceled(true);
                event.setSwingHand(true);
                return;
            }

            // 只能主手持有打开此界面
            if (event.getHand() != InteractionHand.MAIN_HAND) {
                return;
            }

            ItemStack mainHand = player.getMainHandItem();
            if (mainHand.is(ModItems.RECIPE_BINDER.get())
                    && RecipeBinderItem.hasRecipes(mainHand)
                    && (mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS)
            ) {
                if (RecipeBinderOverlay.open(player, mainHand)) {
                    event.setCanceled(true);
                    event.setSwingHand(true);
                }
            }
            return;
        }

        // 右键关闭
        if (event.isUseItem() && RecipeBinderOverlay.isOpen()) {
            RecipeBinderOverlay.close(player, true);
            event.setCanceled(true);
            event.setSwingHand(true);
        }
    }

    @SubscribeEvent
    public static void onMouseScrolling(InputEvent.MouseScrollingEvent event) {
        if (!RecipeBinderOverlay.isOpen()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }
        double delta = event.getScrollDelta();
        if (delta > 0) {
            RecipeBinderOverlay.scroll(player, -1);
            event.setCanceled(true);
        } else if (delta < 0) {
            RecipeBinderOverlay.scroll(player, 1);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            RecipeBinderOverlay.tick();
        }
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        // 打开选取界面后，ESC 退出
        if (RecipeBinderOverlay.isOpen() && event.getScreen() instanceof PauseScreen) {
            RecipeBinderOverlay.close(Minecraft.getInstance().player, true);
            event.setCanceled(true);
        }
    }
}
