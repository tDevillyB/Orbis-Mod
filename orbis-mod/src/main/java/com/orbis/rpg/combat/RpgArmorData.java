package com.orbis.rpg.combat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record RpgArmorData(
        ItemRarityTier rarity,
        String requiredClassId,
        int requiredClassLevel,
        double bonusMaxMana,
        double bonusManaRegen,
        double bonusMagicDamage,
        double bonusSummonDamage
) {
    public static final Codec<RpgArmorData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.xmap(ItemRarityTier::valueOf, ItemRarityTier::name)
                            .fieldOf("rarity").forGetter(RpgArmorData::rarity),
                    Codec.STRING.optionalFieldOf("required_class", "").forGetter(RpgArmorData::requiredClassId),
                    Codec.INT.optionalFieldOf("required_class_level", 0).forGetter(RpgArmorData::requiredClassLevel),
                    Codec.DOUBLE.optionalFieldOf("bonus_max_mana", 0.0D).forGetter(RpgArmorData::bonusMaxMana),
                    Codec.DOUBLE.optionalFieldOf("bonus_mana_regen", 0.0D).forGetter(RpgArmorData::bonusManaRegen),
                    Codec.DOUBLE.optionalFieldOf("bonus_magic_damage", 0.0D).forGetter(RpgArmorData::bonusMagicDamage),
                    Codec.DOUBLE.optionalFieldOf("bonus_summon_damage", 0.0D).forGetter(RpgArmorData::bonusSummonDamage)
            ).apply(instance, RpgArmorData::new)
    );

    public static final StreamCodec<ByteBuf, RpgArmorData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.map(ItemRarityTier::valueOf, ItemRarityTier::name),
            RpgArmorData::rarity,
            ByteBufCodecs.STRING_UTF8,
            RpgArmorData::requiredClassId,
            ByteBufCodecs.VAR_INT,
            RpgArmorData::requiredClassLevel,
            ByteBufCodecs.DOUBLE,
            RpgArmorData::bonusMaxMana,
            ByteBufCodecs.DOUBLE,
            RpgArmorData::bonusManaRegen,
            ByteBufCodecs.DOUBLE,
            RpgArmorData::bonusMagicDamage,
            ByteBufCodecs.DOUBLE,
            RpgArmorData::bonusSummonDamage,
            RpgArmorData::new
    );
}
