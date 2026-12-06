package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncSummonsS2C(int activeSummons) implements CustomPacketPayload {
    public static final Type<SyncSummonsS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "sync_summons"));

    public static final StreamCodec<ByteBuf, SyncSummonsS2C> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncSummonsS2C::activeSummons,
            SyncSummonsS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
