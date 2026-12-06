package com.orbis.rpg.client;

public final class ClientSummonCache {
    private static int activeSummons = 0;

    private ClientSummonCache() {
    }

    public static int getActiveSummons() {
        return activeSummons;
    }

    public static void setActiveSummons(int count) {
        activeSummons = Math.max(0, count);
    }

    public static void clear() {
        activeSummons = 0;
    }
}
