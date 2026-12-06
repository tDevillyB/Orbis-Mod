package com.orbis.rpg.item;

import com.orbis.rpg.OrbisMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OrbisMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ORBIS_TAB =
            CREATIVE_MODE_TABS.register("orbis_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.orbis.main"))
                    .icon(() -> new ItemStack(OrbisItems.APPRENTICE_STAFF.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(OrbisItems.RITUAL_ALTAR.get());
                        output.accept(OrbisItems.RITUAL_PEDESTAL.get());
                        output.accept(OrbisItems.RITUAL_WAND.get());
                        output.accept(OrbisItems.ARCANE_CORE.get());
                        output.accept(OrbisItems.SHADOW_ESSENCE.get());
                        output.accept(OrbisItems.RUNIC_SHARD.get());
                        output.accept(OrbisItems.ARCHON_SIGIL.get());
                        output.accept(OrbisItems.ARCHON_HEART.get());
                        output.accept(OrbisItems.TOME_OF_WISDOM.get());
                        output.accept(OrbisItems.IRON_GREATSWORD.get());
                        output.accept(OrbisItems.RUNEBLADE.get());
                        output.accept(OrbisItems.ARCHON_GREATSWORD.get());
                        output.accept(OrbisItems.HUNTERS_LONGBOW.get());
                        output.accept(OrbisItems.ASTRAL_LONGBOW.get());
                        output.accept(OrbisItems.APPRENTICE_STAFF.get());
                        output.accept(OrbisItems.EMBER_GRIMOIRE.get());
                        output.accept(OrbisItems.ARCHMAGE_STAFF.get());
                        output.accept(OrbisItems.VOID_GRIMOIRE.get());
                        output.accept(OrbisItems.SPIRIT_BELL_RELIC.get());
                        output.accept(OrbisItems.SENTINEL_GRIMOIRE.get());
                        output.accept(OrbisItems.ASTRAL_BELL_RELIC.get());
                        output.accept(OrbisItems.RUNIC_HELMET.get());
                        output.accept(OrbisItems.RUNIC_CHESTPLATE.get());
                        output.accept(OrbisItems.RUNIC_LEGGINGS.get());
                        output.accept(OrbisItems.RUNIC_BOOTS.get());
                        output.accept(OrbisItems.SHADOW_STALKER_SPAWN_EGG.get());
                        output.accept(OrbisItems.RUNIC_GOLEM_SPAWN_EGG.get());
                        output.accept(OrbisItems.ARCHON_BOSS_SPAWN_EGG.get());
                    })
                    .build());

    private OrbisCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
