package com.orbis.rpg.ritual;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.ritual.block.RitualAltarBlock;
import com.orbis.rpg.ritual.block.RitualPedestalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OrbisMod.MOD_ID);

    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR = BLOCKS.register(
            "ritual_altar",
            () -> new RitualAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(3.5F, 8.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> 4))
    );

    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL = BLOCKS.register(
            "ritual_pedestal",
            () -> new RitualPedestalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    private OrbisBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
