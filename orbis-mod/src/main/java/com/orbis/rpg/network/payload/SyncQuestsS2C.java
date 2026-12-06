package com.orbis.rpg.network.payload;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.quest.QuestData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncQuestsS2C(QuestData data) implements CustomPacketPayload {
    public static final Type<SyncQuestsS2C> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "sync_quests"));

    public static final StreamCodec<ByteBuf, SyncQuestsS2C> STREAM_CODEC = StreamCodec.composite(
            QuestData.STREAM_CODEC,
            SyncQuestsS2C::data,
            SyncQuestsS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
