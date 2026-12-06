package com.orbis.rpg.item;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.combat.ItemRarityTier;
import com.orbis.rpg.combat.RpgArmorData;
import com.orbis.rpg.combat.RpgWeaponData;
import com.orbis.rpg.combat.WeaponCategory;
import com.orbis.rpg.mob.item.ArchonSigilItem;
import com.orbis.rpg.ritual.OrbisBlocks;
import com.orbis.rpg.ritual.item.RitualWandItem;
import com.orbis.rpg.ritual.item.TomeOfWisdomItem;
import com.orbis.rpg.summon.OrbisEntities;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OrbisMod.MOD_ID);

    public static final DeferredItem<BlockItem> RITUAL_ALTAR = ITEMS.registerSimpleBlockItem(
            "ritual_altar",
            OrbisBlocks.RITUAL_ALTAR
    );

    public static final DeferredItem<BlockItem> RITUAL_PEDESTAL = ITEMS.registerSimpleBlockItem(
            "ritual_pedestal",
            OrbisBlocks.RITUAL_PEDESTAL
    );

    public static final DeferredItem<Item> ARCANE_CORE = ITEMS.register("arcane_core", () ->
            new Item(new Item.Properties().rarity(Rarity.RARE))
    );

    public static final DeferredItem<Item> RITUAL_WAND = ITEMS.register("ritual_wand", () ->
            new RitualWandItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> TOME_OF_WISDOM = ITEMS.register("tome_of_wisdom", () ->
            new TomeOfWisdomItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE))
    );

    public static final DeferredItem<Item> IRON_GREATSWORD = ITEMS.register("iron_greatsword", () ->
            new RpgGreatswordItem(
                    Tiers.IRON,
                    new Item.Properties()
                            .attributes(SwordItem.createAttributes(Tiers.IRON, 5, -2.7F))
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.PHYSICAL,
                                    ItemRarityTier.RARE,
                                    "orbis:warrior",
                                    1,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:cleave"
                            ))
            )
    );

    public static final DeferredItem<Item> HUNTERS_LONGBOW = ITEMS.register("hunters_longbow", () ->
            new RpgBowItem(
                    new Item.Properties()
                            .durability(512)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.RANGED,
                                    ItemRarityTier.RARE,
                                    "orbis:archer",
                                    1,
                                    0.0D,
                                    2.5D,
                                    0.0D,
                                    0.0D,
                                    "orbis:piercing_volley"
                            ))
            )
    );

    public static final DeferredItem<Item> APPRENTICE_STAFF = ITEMS.register("apprentice_staff", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.MAGIC,
                                    ItemRarityTier.COMMON,
                                    "orbis:mage",
                                    1,
                                    2.0D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:arcane_bolt"
                            ))
            )
    );

    public static final DeferredItem<Item> EMBER_GRIMOIRE = ITEMS.register("ember_grimoire", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.MAGIC,
                                    ItemRarityTier.EPIC,
                                    "orbis:mage",
                                    3,
                                    5.0D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:flame_nova"
                            ))
            )
    );

    public static final DeferredItem<Item> SPIRIT_BELL_RELIC = ITEMS.register("spirit_bell_relic", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.SUMMON,
                                    ItemRarityTier.RARE,
                                    "orbis:summoner",
                                    1,
                                    0.0D,
                                    0.0D,
                                    2.0D,
                                    1.0D,
                                    "orbis:summon_wisp"
                            ))
            )
    );

    public static final DeferredItem<Item> SENTINEL_GRIMOIRE = ITEMS.register("sentinel_grimoire", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.SUMMON,
                                    ItemRarityTier.EPIC,
                                    "orbis:summoner",
                                    2,
                                    0.0D,
                                    0.0D,
                                    4.0D,
                                    1.0D,
                                    "orbis:summon_sentinel"
                            ))
            )
    );

    public static final DeferredItem<Item> RUNEBLADE = ITEMS.register("runeblade", () ->
            new RpgGreatswordItem(
                    Tiers.DIAMOND,
                    new Item.Properties()
                            .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 7, -2.5F))
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.PHYSICAL,
                                    ItemRarityTier.EPIC,
                                    "orbis:warrior|orbis:mage",
                                    2,
                                    4.0D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:rune_slash"
                            ))
            )
    );

    public static final DeferredItem<Item> ASTRAL_LONGBOW = ITEMS.register("astral_longbow", () ->
            new RpgBowItem(
                    new Item.Properties()
                            .durability(860)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.RANGED,
                                    ItemRarityTier.EPIC,
                                    "orbis:archer",
                                    2,
                                    0.0D,
                                    5.5D,
                                    0.0D,
                                    0.0D,
                                    "orbis:piercing_volley"
                            ))
            )
    );

    public static final DeferredItem<Item> ARCHMAGE_STAFF = ITEMS.register("archmage_staff", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.MAGIC,
                                    ItemRarityTier.LEGENDARY,
                                    "orbis:mage",
                                    3,
                                    8.5D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:flame_nova"
                            ))
            )
    );

    public static final DeferredItem<Item> ASTRAL_BELL_RELIC = ITEMS.register("astral_bell_relic", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.SUMMON,
                                    ItemRarityTier.EPIC,
                                    "orbis:summoner|orbis:mage",
                                    2,
                                    0.0D,
                                    0.0D,
                                    6.0D,
                                    2.0D,
                                    "orbis:summon_sentinel"
                            ))
            )
    );

    public static final DeferredItem<Item> SHADOW_ESSENCE = ITEMS.register("shadow_essence", () ->
            new Item(new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> RUNIC_SHARD = ITEMS.register("runic_shard", () ->
            new Item(new Item.Properties().rarity(Rarity.UNCOMMON))
    );

    public static final DeferredItem<Item> ARCHON_HEART = ITEMS.register("archon_heart", () ->
            new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant())
    );

    public static final DeferredItem<Item> ARCHON_SIGIL = ITEMS.register("archon_sigil", () ->
            new ArchonSigilItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC))
    );

    public static final DeferredItem<Item> ARCHON_GREATSWORD = ITEMS.register("archon_greatsword", () ->
            new RpgGreatswordItem(
                    Tiers.NETHERITE,
                    new Item.Properties()
                            .fireResistant()
                            .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 9, -2.4F))
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.PHYSICAL,
                                    ItemRarityTier.LEGENDARY,
                                    "orbis:warrior",
                                    3,
                                    3.0D,
                                    0.0D,
                                    0.0D,
                                    0.0D,
                                    "orbis:seismic_slam"
                            ))
            )
    );

    public static final DeferredItem<Item> VOID_GRIMOIRE = ITEMS.register("void_grimoire", () ->
            new RpgMagicWeaponItem(
                    new Item.Properties()
                            .stacksTo(1)
                            .fireResistant()
                            .component(OrbisDataComponents.RPG_WEAPON.get(), new RpgWeaponData(
                                    WeaponCategory.MAGIC,
                                    ItemRarityTier.LEGENDARY,
                                    "orbis:mage|orbis:summoner",
                                    4,
                                    10.0D,
                                    0.0D,
                                    4.0D,
                                    1.0D,
                                    "orbis:void_cataclysm"
                            ))
            )
    );

    public static final DeferredItem<ArmorItem> RUNIC_HELMET = ITEMS.register("runic_helmet", () ->
            new RpgArmorItem(
                    OrbisArmorMaterials.RUNIC,
                    ArmorItem.Type.HELMET,
                    new Item.Properties()
                            .durability(ArmorItem.Type.HELMET.getDurability(33))
                            .component(OrbisDataComponents.RPG_ARMOR.get(), new RpgArmorData(
                                    ItemRarityTier.EPIC, "", 0, 20.0D, 0.5D, 1.5D, 1.0D
                            ))
            )
    );

    public static final DeferredItem<ArmorItem> RUNIC_CHESTPLATE = ITEMS.register("runic_chestplate", () ->
            new RpgArmorItem(
                    OrbisArmorMaterials.RUNIC,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Properties()
                            .durability(ArmorItem.Type.CHESTPLATE.getDurability(33))
                            .component(OrbisDataComponents.RPG_ARMOR.get(), new RpgArmorData(
                                    ItemRarityTier.EPIC, "", 0, 35.0D, 1.0D, 2.5D, 2.0D
                            ))
            )
    );

    public static final DeferredItem<ArmorItem> RUNIC_LEGGINGS = ITEMS.register("runic_leggings", () ->
            new RpgArmorItem(
                    OrbisArmorMaterials.RUNIC,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Properties()
                            .durability(ArmorItem.Type.LEGGINGS.getDurability(33))
                            .component(OrbisDataComponents.RPG_ARMOR.get(), new RpgArmorData(
                                    ItemRarityTier.EPIC, "", 0, 25.0D, 0.75D, 2.0D, 1.5D
                            ))
            )
    );

    public static final DeferredItem<ArmorItem> RUNIC_BOOTS = ITEMS.register("runic_boots", () ->
            new RpgArmorItem(
                    OrbisArmorMaterials.RUNIC,
                    ArmorItem.Type.BOOTS,
                    new Item.Properties()
                            .durability(ArmorItem.Type.BOOTS.getDurability(33))
                            .component(OrbisDataComponents.RPG_ARMOR.get(), new RpgArmorData(
                                    ItemRarityTier.EPIC, "", 0, 20.0D, 0.5D, 1.5D, 1.0D
                            ))
            )
    );

    public static final DeferredItem<DeferredSpawnEggItem> SHADOW_STALKER_SPAWN_EGG = ITEMS.register(
            "shadow_stalker_spawn_egg",
            () -> new DeferredSpawnEggItem(OrbisEntities.SHADOW_STALKER, 0x1A1526, 0x9C42F5, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> RUNIC_GOLEM_SPAWN_EGG = ITEMS.register(
            "runic_golem_spawn_egg",
            () -> new DeferredSpawnEggItem(OrbisEntities.RUNIC_GOLEM, 0x3D4352, 0x5CE1E6, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> ARCHON_BOSS_SPAWN_EGG = ITEMS.register(
            "archon_boss_spawn_egg",
            () -> new DeferredSpawnEggItem(OrbisEntities.ARCHON_BOSS, 0x2B1945, 0xE8B938, new Item.Properties())
    );

    private OrbisItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
