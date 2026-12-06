package com.orbis.rpg.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityCooldowns {
    private static final Map<UUID, Map<ResourceLocation, Long>> COOLDOWNS = new HashMap<>();

    private AbilityCooldowns() {
    }

    public static boolean isOnCooldown(ServerPlayer player, ResourceLocation abilityId) {
        return getRemainingTicks(player, abilityId) > 0;
    }

    public static int getRemainingTicks(ServerPlayer player, ResourceLocation abilityId) {
        Map<ResourceLocation, Long> map = COOLDOWNS.get(player.getUUID());
        if (map == null) {
            return 0;
        }
        long expiry = map.getOrDefault(abilityId, 0L);
        long now = player.serverLevel().getGameTime();
        return (int) Math.max(0L, expiry - now);
    }

    public static void setCooldown(ServerPlayer player, ResourceLocation abilityId, int ticks) {
        if (ticks <= 0) {
            return;
        }
        long expiry = player.serverLevel().getGameTime() + ticks;
        COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>()).put(abilityId, expiry);
    }

    public static void clearPlayer(UUID playerId) {
        COOLDOWNS.remove(playerId);
    }
}
