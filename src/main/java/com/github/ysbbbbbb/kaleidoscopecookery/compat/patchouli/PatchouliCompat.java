package com.github.ysbbbbbb.kaleidoscopecookery.compat.patchouli;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import vazkii.patchouli.common.item.ItemModBook;

public final class PatchouliCompat {
    public static final String PATCHOULI_ID = "patchouli";
    private static final ResourceLocation COOKERY_MANUAL = ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "cookery_manual");

    public static void addBookToCreativeTab(CreativeModeTab.Output output) {
        output.accept(ItemModBook.forBook(COOKERY_MANUAL));
    }
}
