package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncManaS2C(double currentMana) implements CustomPacketPayload {
    public static final Type<SyncManaS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "sync_mana"));

    public static final StreamCodec<ByteBuf, SyncManaS2C> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE,
            SyncManaS2C::currentMana,
            SyncManaS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
