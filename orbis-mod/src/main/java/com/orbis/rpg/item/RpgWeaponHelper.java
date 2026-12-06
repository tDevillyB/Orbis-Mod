package com.orbis.rpg.item;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.ability.AbilityDefinition;
import com.orbis.rpg.ability.AbilityRegistry;
import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.combat.RpgArmorData;
import com.orbis.rpg.combat.RpgWeaponData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.List;

public final class RpgWeaponHelper {
    private static final ResourceLocation WEAPON_MAGIC_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "weapon_magic_damage");
    private static final ResourceLocation WEAPON_RANGED_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "weapon_ranged_damage");
    private static final ResourceLocation WEAPON_SUMMON_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "weapon_summon_damage");
    private static final ResourceLocation WEAPON_MAX_SUMMONS_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "weapon_max_summons");

    private RpgWeaponHelper() {
    }

    public static void registerEvents(IEventBus gameEventBus) {
        gameEventBus.addListener(RpgWeaponHelper::onItemAttributeModifiers);
    }

    private static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        RpgWeaponData data = stack.get(OrbisDataComponents.RPG_WEAPON.get());
        if (data != null) {
            if (data.bonusMagicDamage() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.MAGIC_DAMAGE,
                        new AttributeModifier(WEAPON_MAGIC_MODIFIER, data.bonusMagicDamage(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
            }

            if (data.bonusRangedDamage() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.RANGED_DAMAGE,
                        new AttributeModifier(WEAPON_RANGED_MODIFIER, data.bonusRangedDamage(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
            }

            if (data.bonusSummonDamage() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.SUMMON_DAMAGE,
                        new AttributeModifier(WEAPON_SUMMON_MODIFIER, data.bonusSummonDamage(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HAND
                );
            }

            if (data.bonusMaxSummons() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.MAX_SUMMONS,
                        new AttributeModifier(WEAPON_MAX_SUMMONS_MODIFIER, data.bonusMaxSummons(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HAND
                );
            }
        }

        RpgArmorData armorData = stack.get(OrbisDataComponents.RPG_ARMOR.get());
        if (armorData != null && stack.getItem() instanceof ArmorItem armorItem) {
            EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(armorItem.getEquipmentSlot());
            String slotName = armorItem.getEquipmentSlot().getName();
            if (armorData.bonusMaxMana() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.MAX_MANA,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "armor_max_mana_" + slotName),
                                armorData.bonusMaxMana(),
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        slotGroup
                );
            }
            if (armorData.bonusManaRegen() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.MANA_REGEN,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "armor_mana_regen_" + slotName),
                                armorData.bonusManaRegen(),
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        slotGroup
                );
            }
            if (armorData.bonusMagicDamage() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.MAGIC_DAMAGE,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "armor_magic_dmg_" + slotName),
                                armorData.bonusMagicDamage(),
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        slotGroup
                );
            }
            if (armorData.bonusSummonDamage() != 0.0D) {
                event.addModifier(
                        OrbisAttributes.SUMMON_DAMAGE,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(OrbisMod.MOD_ID, "armor_summon_dmg_" + slotName),
                                armorData.bonusSummonDamage(),
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        slotGroup
                );
            }
        }
    }

    public static void appendWeaponTooltip(ItemStack stack, List<Component> tooltip) {
        RpgWeaponData data = stack.get(OrbisDataComponents.RPG_WEAPON.get());
        if (data == null) {
            return;
        }

        tooltip.add(Component.translatable(data.rarity().getTranslationKey())
                .withStyle(data.rarity().getColor())
                .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.translatable(data.category().getTranslationKey()).withStyle(ChatFormatting.GRAY)));

        if (!data.requiredClassId().isEmpty() && data.requiredClassLevel() > 0) {
            String className = data.requiredClassId().replace("orbis:", "").replace("|", " / ");
            tooltip.add(Component.translatable("tooltip.orbis.requires_class", className, data.requiredClassLevel())
                    .withStyle(ChatFormatting.YELLOW));
        }

        if (!data.boundAbilityId().isEmpty()) {
            AbilityRegistry.get(data.boundAbilityId()).ifPresent((AbilityDefinition ability) -> {
                tooltip.add(Component.translatable(
                        "tooltip.orbis.bound_ability",
                        Component.translatable(ability.nameKey())
                ).withStyle(ChatFormatting.AQUA));
                if (ability.manaCost() > 0.0D) {
                    tooltip.add(Component.translatable("tooltip.orbis.mana_cost", Math.round(ability.manaCost()))
                            .withStyle(ChatFormatting.BLUE));
                }
            });
        }
    }

    public static void appendArmorTooltip(ItemStack stack, List<Component> tooltip) {
        RpgArmorData armorData = stack.get(OrbisDataComponents.RPG_ARMOR.get());
        if (armorData == null) {
            return;
        }
        tooltip.add(Component.translatable(armorData.rarity().getTranslationKey())
                .withStyle(armorData.rarity().getColor())
                .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.translatable("category.orbis.armor").withStyle(ChatFormatting.GRAY)));
    }
}
