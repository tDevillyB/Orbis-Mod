package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncCooldownS2C(ResourceLocation abilityId, int cooldownTicks) implements CustomPacketPayload {
    public static final Type<SyncCooldownS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "sync_cooldown"));

    public static final StreamCodec<ByteBuf, SyncCooldownS2C> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            SyncCooldownS2C::abilityId,
            ByteBufCodecs.VAR_INT,
            SyncCooldownS2C::cooldownTicks,
            SyncCooldownS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
