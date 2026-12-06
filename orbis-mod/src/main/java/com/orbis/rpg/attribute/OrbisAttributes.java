package com.orbis.rpg.attribute;

import com.orbis.rpg.OrbisMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, OrbisMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> MAX_MANA = ATTRIBUTES.register(
            "max_mana",
            () -> new RangedAttribute("attribute.name.orbis.max_mana", 0.0D, 0.0D, 100_000.0D).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> MANA_REGEN = ATTRIBUTES.register(
            "mana_regen",
            () -> new RangedAttribute("attribute.name.orbis.mana_regen", 0.0D, 0.0D, 1_000.0D).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> MAGIC_DAMAGE = ATTRIBUTES.register(
            "magic_damage",
            () -> new RangedAttribute("attribute.name.orbis.magic_damage", 0.0D, 0.0D, 10_000.0D).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> RANGED_DAMAGE = ATTRIBUTES.register(
            "ranged_damage",
            () -> new RangedAttribute("attribute.name.orbis.ranged_damage", 0.0D, 0.0D, 10_000.0D).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> SUMMON_DAMAGE = ATTRIBUTES.register(
            "summon_damage",
            () -> new RangedAttribute("attribute.name.orbis.summon_damage", 0.0D, 0.0D, 10_000.0D).setSyncable(true)
    );

    public static final DeferredHolder<Attribute, Attribute> MAX_SUMMONS = ATTRIBUTES.register(
            "max_summons",
            () -> new RangedAttribute("attribute.name.orbis.max_summons", 0.0D, 0.0D, 64.0D).setSyncable(true)
    );

    private OrbisAttributes() {
    }

    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(OrbisAttributes::onEntityAttributeModification);
    }

    private static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, MAX_MANA);
        event.add(EntityType.PLAYER, MANA_REGEN);
        event.add(EntityType.PLAYER, MAGIC_DAMAGE);
        event.add(EntityType.PLAYER, RANGED_DAMAGE);
        event.add(EntityType.PLAYER, SUMMON_DAMAGE);
        event.add(EntityType.PLAYER, MAX_SUMMONS);
    }
}
