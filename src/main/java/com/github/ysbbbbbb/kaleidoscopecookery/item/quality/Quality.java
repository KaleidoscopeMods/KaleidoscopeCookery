package com.github.ysbbbbbb.kaleidoscopecookery.item.quality;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;

public enum Quality implements StringRepresentable {
    /**
     * 极佳、优秀、普通、生疏
     */
    SUPERB(0, "superb", ChatFormatting.GOLD, 0.95, 3),
    EXCELLENT(1, "excellent", ChatFormatting.GREEN, 0.82, 2),
    STANDARD(2, "standard", ChatFormatting.WHITE, 0.55, 1),
    POOR(3, "poor", ChatFormatting.DARK_GRAY, 0, 1);

    public static final IntFunction<Quality> BY_ID = ByIdMap.continuous(
            Quality::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
    );

    public static final Codec<Quality> CODEC = StringRepresentable.fromEnum(Quality::values);
    public static final StreamCodec<ByteBuf, Quality> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Quality::getId);

    private final int id;
    private final String name;
    private final ChatFormatting color;
    private final double score;
    private final int outputMultiplier;

    Quality(int id, String name, ChatFormatting color, double score, int outputMultiplier) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.score = score;
        this.outputMultiplier = outputMultiplier;
    }

    public int getId() {
        return id;
    }

    @Override
    @NotNull
    public String getSerializedName() {
        return this.name;
    }

    public ChatFormatting getColor() {
        return color;
    }

    public double getScore() {
        return score;
    }

    public int getOutputMultiplier() {
        return outputMultiplier;
    }

    public MutableComponent getTooltip() {
        String key = "tooltip.kaleidoscope_cookery.cuisine_quality.%s".formatted(this.name);
        return Component.translatable(key).withStyle(this.color);
    }
}
