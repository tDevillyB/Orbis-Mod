package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenCharacterScreenS2C(boolean creationMode) implements CustomPacketPayload {
    public static final Type<OpenCharacterScreenS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "open_character_screen"));

    public static final StreamCodec<ByteBuf, OpenCharacterScreenS2C> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            OpenCharacterScreenS2C::creationMode,
            OpenCharacterScreenS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
