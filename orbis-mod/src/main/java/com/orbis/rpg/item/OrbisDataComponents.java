package com.orbis.rpg.item;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.combat.RpgArmorData;
import com.orbis.rpg.combat.RpgWeaponData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OrbisMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RpgWeaponData>> RPG_WEAPON =
            DATA_COMPONENTS.registerComponentType("rpg_weapon", builder -> builder
                    .persistent(RpgWeaponData.CODEC)
                    .networkSynchronized(RpgWeaponData.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RpgArmorData>> RPG_ARMOR =
            DATA_COMPONENTS.registerComponentType("rpg_armor", builder -> builder
                    .persistent(RpgArmorData.CODEC)
                    .networkSynchronized(RpgArmorData.STREAM_CODEC)
            );

    private OrbisDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
