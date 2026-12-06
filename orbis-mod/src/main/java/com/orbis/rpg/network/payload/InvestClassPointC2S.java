package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record InvestClassPointC2S(ResourceLocation classId) implements CustomPacketPayload {
    public static final Type<InvestClassPointC2S> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "invest_class_point"));

    public static final StreamCodec<ByteBuf, InvestClassPointC2S> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            InvestClassPointC2S::classId,
            InvestClassPointC2S::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
