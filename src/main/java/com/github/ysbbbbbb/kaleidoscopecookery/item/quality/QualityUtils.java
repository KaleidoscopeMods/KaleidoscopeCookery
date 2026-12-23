package com.github.ysbbbbbb.kaleidoscopecookery.item.quality;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class QualityUtils {
    public static void sendFlexResultTip(LivingEntity user, Quality quality, int count) {
        if (user instanceof ServerPlayer serverPlayer) {
            MutableComponent message = Component.translatable(
                    "tip.kaleidoscope_cookery.kitchen.flex_result",
                    quality.getTooltip(), count
            );
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }
    }
}
