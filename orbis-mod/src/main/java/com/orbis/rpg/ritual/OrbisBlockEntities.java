package com.orbis.rpg.ritual;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.ritual.block.RitualAltarBlockEntity;
import com.orbis.rpg.ritual.block.RitualPedestalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OrbisMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RitualAltarBlockEntity>> RITUAL_ALTAR =
            BLOCK_ENTITY_TYPES.register("ritual_altar", () ->
                    BlockEntityType.Builder.of(
                            RitualAltarBlockEntity::new,
                            OrbisBlocks.RITUAL_ALTAR.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RitualPedestalBlockEntity>> RITUAL_PEDESTAL =
            BLOCK_ENTITY_TYPES.register("ritual_pedestal", () ->
                    BlockEntityType.Builder.of(
                            RitualPedestalBlockEntity::new,
                            OrbisBlocks.RITUAL_PEDESTAL.get()
                    ).build(null)
            );

    private OrbisBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
