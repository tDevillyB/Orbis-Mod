package com.orbis.rpg.worldgen;

import com.orbis.rpg.OrbisMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public final class OrbisLootTables {
    public static final ResourceKey<LootTable> RUNIC_SHRINE_CHEST = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "chests/runic_shrine")
    );

    private OrbisLootTables() {
    }
}
