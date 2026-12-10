package com.github.ysbbbbbb.kaleidoscopecookery.network.message;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RecipeBinderSelectMessage(int selectedSlot) {
    public static void encode(RecipeBinderSelectMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.selectedSlot);
    }

    public static RecipeBinderSelectMessage decode(FriendlyByteBuf buf) {
        return new RecipeBinderSelectMessage(buf.readVarInt());
    }

    public static void handle(RecipeBinderSelectMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide().isServer()) {
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                ItemStack mainHandItem = player.getMainHandItem();
                if (!mainHandItem.is(ModItems.RECIPE_BINDER.get())) {
                    return;
                }
                RecipeBinderItem.setSelectedIndex(mainHandItem, message.selectedSlot);
            });
        }
        context.setPacketHandled(true);
    }
}
