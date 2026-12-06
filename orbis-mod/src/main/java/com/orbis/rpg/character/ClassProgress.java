package com.orbis.rpg.character;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ClassProgress(int level, long xp) {
    public static final ClassProgress EMPTY = new ClassProgress(0, 0L);

    public static final Codec<ClassProgress> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("level", 0).forGetter(ClassProgress::level),
                    Codec.LONG.optionalFieldOf("xp", 0L).forGetter(ClassProgress::xp)
            ).apply(instance, ClassProgress::new)
    );

    public ClassProgress {
        level = Math.max(0, level);
        xp = Math.max(0L, xp);
    }
}
