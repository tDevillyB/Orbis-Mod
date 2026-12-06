package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CreateCharacterC2S(ResourceLocation originId, ResourceLocation startingClassId)
        implements CustomPacketPayload {

    public static final Type<CreateCharacterC2S> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "create_character"));

    public static final StreamCodec<ByteBuf, CreateCharacterC2S> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            CreateCharacterC2S::originId,
            ResourceLocation.STREAM_CODEC,
            CreateCharacterC2S::startingClassId,
            CreateCharacterC2S::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
