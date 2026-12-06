package com.orbis.rpg.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record QuestData(
        Map<String, Integer> progress,
        List<String> claimed
) {
    public static final Codec<QuestData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("progress", Map.of())
                            .forGetter(QuestData::progress),
                    Codec.STRING.listOf().optionalFieldOf("claimed", List.of())
                            .forGetter(QuestData::claimed)
            ).apply(instance, QuestData::new)
    );

    public static final StreamCodec<ByteBuf, QuestData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT),
            QuestData::progress,
            ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.STRING_UTF8),
            QuestData::claimed,
            QuestData::new
    );

    public QuestData {
        progress = progress == null ? Map.of() : Map.copyOf(progress);
        claimed = claimed == null ? List.of() : List.copyOf(claimed);
    }

    public static QuestData createDefault() {
        return new QuestData(Map.of(), List.of());
    }

    public int getProgress(ResourceLocation questId) {
        return progress.getOrDefault(questId.toString(), 0);
    }

    public boolean isClaimed(ResourceLocation questId) {
        return claimed.contains(questId.toString());
    }

    public QuestData withProgress(ResourceLocation questId, int count) {
        Map<String, Integer> next = new HashMap<>(progress);
        next.put(questId.toString(), Math.max(0, count));
        return new QuestData(next, claimed);
    }

    public QuestData withClaimed(ResourceLocation questId) {
        if (isClaimed(questId)) {
            return this;
        }
        List<String> next = new ArrayList<>(claimed);
        next.add(questId.toString());
        return new QuestData(progress, next);
    }
}
