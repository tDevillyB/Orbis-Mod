package com.orbis.rpg.worldgen;

import com.orbis.rpg.OrbisMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, OrbisMod.MOD_ID);

    public static final DeferredHolder<Feature<?>, RunicShrineFeature> RUNIC_SHRINE =
            FEATURES.register("runic_shrine", () -> new RunicShrineFeature(NoneFeatureConfiguration.CODEC));

    private OrbisFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
