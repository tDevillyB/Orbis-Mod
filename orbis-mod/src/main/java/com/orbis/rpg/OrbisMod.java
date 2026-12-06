package com.orbis.rpg;

import com.mojang.logging.LogUtils;
import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.GameplayXpHandler;
import com.orbis.rpg.character.OrbisAttachments;
import com.orbis.rpg.character.PlayerLifecycleHandler;
import com.orbis.rpg.command.OrbisCommands;
import com.orbis.rpg.config.OrbisServerConfig;
import com.orbis.rpg.item.OrbisArmorMaterials;
import com.orbis.rpg.item.OrbisCreativeTabs;
import com.orbis.rpg.item.OrbisDataComponents;
import com.orbis.rpg.item.OrbisItems;
import com.orbis.rpg.item.RpgWeaponHelper;
import com.orbis.rpg.magic.ManaTickHandler;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.ritual.OrbisBlockEntities;
import com.orbis.rpg.ritual.OrbisBlocks;
import com.orbis.rpg.summon.OrbisEntities;
import com.orbis.rpg.worldgen.OrbisFeatures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(OrbisMod.MOD_ID)
public class OrbisMod {
    public static final String MOD_ID = "orbis";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OrbisMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, OrbisServerConfig.SPEC);

        OrbisRegistries.register(modEventBus);
        OrbisAttachments.register(modEventBus);
        OrbisAttributes.register(modEventBus);
        OrbisDataComponents.register(modEventBus);
        OrbisBlocks.register(modEventBus);
        OrbisBlockEntities.register(modEventBus);
        OrbisArmorMaterials.register(modEventBus);
        OrbisItems.register(modEventBus);
        OrbisEntities.register(modEventBus);
        OrbisFeatures.register(modEventBus);
        OrbisCreativeTabs.register(modEventBus);
        OrbisNetwork.register(modEventBus);

        PlayerLifecycleHandler.register(NeoForge.EVENT_BUS);
        GameplayXpHandler.register(NeoForge.EVENT_BUS);
        ManaTickHandler.register(NeoForge.EVENT_BUS);
        RpgWeaponHelper.registerEvents(NeoForge.EVENT_BUS);
        OrbisCommands.register(NeoForge.EVENT_BUS);

        LOGGER.info("Orbis RPG systems initialized.");
    }
}
