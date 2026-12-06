package com.orbis.rpg.combat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Locale;

public record RpgWeaponData(
        WeaponCategory category,
        ItemRarityTier rarity,
        String requiredClassId,
        int requiredClassLevel,
        double bonusMagicDamage,
        double bonusRangedDamage,
        double bonusSummonDamage,
        double bonusMaxSummons,
        String boundAbilityId
) {
    private static final Codec<WeaponCategory> CATEGORY_CODEC = Codec.STRING.comapFlatMap(
            raw -> {
                try {
                    return DataResult.success(WeaponCategory.valueOf(raw.trim().toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException ex) {
                    return DataResult.error(() -> "Unknown weapon category: " + raw);
                }
            },
            c -> c.name().toLowerCase(Locale.ROOT)
    );

    private static final Codec<ItemRarityTier> RARITY_CODEC = Codec.STRING.comapFlatMap(
            raw -> {
                try {
                    return DataResult.success(ItemRarityTier.valueOf(raw.trim().toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException ex) {
                    return DataResult.error(() -> "Unknown item rarity: " + raw);
                }
            },
            r -> r.name().toLowerCase(Locale.ROOT)
    );

    public static final Codec<RpgWeaponData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    CATEGORY_CODEC.fieldOf("category").forGetter(RpgWeaponData::category),
                    RARITY_CODEC.optionalFieldOf("rarity", ItemRarityTier.COMMON).forGetter(RpgWeaponData::rarity),
                    Codec.STRING.optionalFieldOf("required_class", "").forGetter(RpgWeaponData::requiredClassId),
                    Codec.INT.optionalFieldOf("required_level", 0).forGetter(RpgWeaponData::requiredClassLevel),
                    Codec.DOUBLE.optionalFieldOf("bonus_magic_damage", 0.0D).forGetter(RpgWeaponData::bonusMagicDamage),
                    Codec.DOUBLE.optionalFieldOf("bonus_ranged_damage", 0.0D).forGetter(RpgWeaponData::bonusRangedDamage),
                    Codec.DOUBLE.optionalFieldOf("bonus_summon_damage", 0.0D).forGetter(RpgWeaponData::bonusSummonDamage),
                    Codec.DOUBLE.optionalFieldOf("bonus_max_summons", 0.0D).forGetter(RpgWeaponData::bonusMaxSummons),
                    Codec.STRING.optionalFieldOf("bound_ability", "").forGetter(RpgWeaponData::boundAbilityId)
            ).apply(instance, RpgWeaponData::new)
    );

    public static final StreamCodec<ByteBuf, RpgWeaponData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public RpgWeaponData {
        requiredClassId = requiredClassId == null ? "" : requiredClassId;
        requiredClassLevel = Math.max(0, requiredClassLevel);
        boundAbilityId = boundAbilityId == null ? "" : boundAbilityId;
    }
}
