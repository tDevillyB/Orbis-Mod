package com.orbis.rpg.client;

import com.orbis.rpg.client.screen.CharacterCreationScreen;
import com.orbis.rpg.client.screen.CharacterSheetScreen;
import net.minecraft.client.Minecraft;

public final class ClientScreenOpener {
    private ClientScreenOpener() {
    }

    public static void openCharacterScreen(boolean creationMode) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        if (creationMode || !ClientCharacterCache.get().characterCreated()) {
            minecraft.setScreen(new CharacterCreationScreen());
        } else {
            minecraft.setScreen(new CharacterSheetScreen());
        }
    }
}
