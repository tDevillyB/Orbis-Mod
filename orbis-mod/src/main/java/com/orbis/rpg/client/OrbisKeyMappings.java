package com.orbis.rpg.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.orbis.rpg.OrbisMod;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = OrbisMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OrbisKeyMappings {
    public static final KeyMapping OPEN_CHARACTER_SCREEN = new KeyMapping(
            "key.orbis.open_character_screen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.orbis"
    );

    public static final KeyMapping CAST_PRIMARY_SKILL = new KeyMapping(
            "key.orbis.cast_primary_skill",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.orbis"
    );

    public static final KeyMapping CAST_SECONDARY_SKILL = new KeyMapping(
            "key.orbis.cast_secondary_skill",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.orbis"
    );

    private OrbisKeyMappings() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CHARACTER_SCREEN);
        event.register(CAST_PRIMARY_SKILL);
        event.register(CAST_SECONDARY_SKILL);
    }
}
