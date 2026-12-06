package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.character.CharacterData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncCharacterFullS2C(CharacterData data) implements CustomPacketPayload {
    public static final Type<SyncCharacterFullS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "sync_character_full"));

    public static final StreamCodec<ByteBuf, SyncCharacterFullS2C> STREAM_CODEC = StreamCodec.composite(
            CharacterData.STREAM_CODEC,
            SyncCharacterFullS2C::data,
            SyncCharacterFullS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
