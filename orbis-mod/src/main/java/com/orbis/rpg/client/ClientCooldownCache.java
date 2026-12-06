package com.orbis.rpg.client;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public final class ClientCooldownCache {
    private static final Map<ResourceLocation, Long> EXPIRY_MILLIS = new HashMap<>();
    private static final Map<ResourceLocation, Integer> TOTAL_TICKS = new HashMap<>();

    private ClientCooldownCache() {
    }

    public static void setCooldown(ResourceLocation abilityId, int ticks) {
        if (ticks <= 0) {
            EXPIRY_MILLIS.remove(abilityId);
            TOTAL_TICKS.remove(abilityId);
            return;
        }
        EXPIRY_MILLIS.put(abilityId, System.currentTimeMillis() + ticks * 50L);
        TOTAL_TICKS.put(abilityId, ticks);
    }

    public static double getRemainingSeconds(ResourceLocation abilityId) {
        Long expiry = EXPIRY_MILLIS.get(abilityId);
        if (expiry == null) {
            return 0.0D;
        }
        long remainingMs = expiry - System.currentTimeMillis();
        if (remainingMs <= 0L) {
            EXPIRY_MILLIS.remove(abilityId);
            TOTAL_TICKS.remove(abilityId);
            return 0.0D;
        }
        return remainingMs / 1000.0D;
    }

    public static float getCooldownProgress(ResourceLocation abilityId) {
        double remainingSec = getRemainingSeconds(abilityId);
        int totalTicks = TOTAL_TICKS.getOrDefault(abilityId, 0);
        if (remainingSec <= 0.0D || totalTicks <= 0) {
            return 0.0F;
        }
        return (float) Math.min(1.0D, remainingSec / (totalTicks / 20.0D));
    }

    public static void clear() {
        EXPIRY_MILLIS.clear();
        TOTAL_TICKS.clear();
    }
}
