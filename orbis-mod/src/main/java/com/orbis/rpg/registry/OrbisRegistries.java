package com.orbis.rpg.registry;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.origin.OriginDefinition;
import com.orbis.rpg.ritual.RitualRecipeDefinition;
import com.orbis.rpg.rpgclass.RpgClassDefinition;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

public final class OrbisRegistries {
    public static final ResourceKey<Registry<OriginDefinition>> ORIGIN_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "origins"));

    public static final ResourceKey<Registry<RpgClassDefinition>> CLASS_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "classes"));

    public static final ResourceKey<Registry<RitualRecipeDefinition>> RITUAL_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "rituals"));

    private OrbisRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(OrbisRegistries::onNewDataPackRegistry);
    }

    private static void onNewDataPackRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(ORIGIN_REGISTRY_KEY, OriginDefinition.CODEC, OriginDefinition.CODEC);
        event.dataPackRegistry(CLASS_REGISTRY_KEY, RpgClassDefinition.CODEC, RpgClassDefinition.CODEC);
        event.dataPackRegistry(RITUAL_REGISTRY_KEY, RitualRecipeDefinition.CODEC, RitualRecipeDefinition.CODEC);
    }
}
