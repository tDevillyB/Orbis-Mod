package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClaimQuestC2S(ResourceLocation questId) implements CustomPacketPayload {
    public static final Type<ClaimQuestC2S> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "claim_quest"));

    public static final StreamCodec<ByteBuf, ClaimQuestC2S> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            ClaimQuestC2S::questId,
            ClaimQuestC2S::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
