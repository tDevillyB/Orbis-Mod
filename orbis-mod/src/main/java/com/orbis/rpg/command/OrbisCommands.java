package com.orbis.rpg.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.character.ClassProgress;
import com.orbis.rpg.character.ProgressionMath;
import com.orbis.rpg.quest.QuestData;
import com.orbis.rpg.quest.QuestDefinition;
import com.orbis.rpg.quest.QuestRegistry;
import com.orbis.rpg.quest.QuestService;
import com.orbis.rpg.summon.SummonManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Map;

public final class OrbisCommands {
    private OrbisCommands() {
    }

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(OrbisCommands::onRegisterCommands);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("orbis")
                        .then(Commands.literal("status")
                                .executes(ctx -> showStatus(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(ctx -> showStatus(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))
                                )
                        )
                        .then(Commands.literal("addxp")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", LongArgumentType.longArg(1L))
                                        .executes(ctx -> addGeneralXp(
                                                ctx.getSource(),
                                                ctx.getSource().getPlayerOrException(),
                                                LongArgumentType.getLong(ctx, "amount")
                                        ))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> addGeneralXp(
                                                        ctx.getSource(),
                                                        EntityArgument.getPlayer(ctx, "target"),
                                                        LongArgumentType.getLong(ctx, "amount")
                                                ))
                                        )
                                )
                        )
                        .then(Commands.literal("addclassxp")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("classId", StringArgumentType.word())
                                        .then(Commands.argument("amount", LongArgumentType.longArg(1L))
                                                .executes(ctx -> addClassXp(
                                                        ctx.getSource(),
                                                        ctx.getSource().getPlayerOrException(),
                                                        StringArgumentType.getString(ctx, "classId"),
                                                        LongArgumentType.getLong(ctx, "amount")
                                                ))
                                                .then(Commands.argument("target", EntityArgument.player())
                                                        .executes(ctx -> addClassXp(
                                                                ctx.getSource(),
                                                                EntityArgument.getPlayer(ctx, "target"),
                                                                StringArgumentType.getString(ctx, "classId"),
                                                                LongArgumentType.getLong(ctx, "amount")
                                                        ))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("setmana")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                                        .executes(ctx -> setMana(
                                                ctx.getSource(),
                                                ctx.getSource().getPlayerOrException(),
                                                DoubleArgumentType.getDouble(ctx, "amount")
                                        ))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> setMana(
                                                        ctx.getSource(),
                                                        EntityArgument.getPlayer(ctx, "target"),
                                                        DoubleArgumentType.getDouble(ctx, "amount")
                                                ))
                                        )
                                )
                        )
                        .then(Commands.literal("summons")
                                .then(Commands.literal("dismiss")
                                        .executes(ctx -> dismissSummons(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .requires(source -> source.hasPermission(2))
                                                .executes(ctx -> dismissSummons(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))
                                        )
                                )
                        )
                        .then(Commands.literal("quests")
                                .executes(ctx -> showQuests(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        )
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> resetCharacter(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> resetCharacter(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))
                                )
                        )
        );
    }

    private static int showStatus(CommandSourceStack source, ServerPlayer target) {
        CharacterData data = CharacterService.get(target);
        long nextGeneralXp = ProgressionMath.getRequiredGeneralXp(data.generalLevel());
        double maxMana = CharacterService.getMaxMana(target);

        source.sendSuccess(() -> Component.translatable("orbis.command.status.header", target.getName()), false);
        source.sendSuccess(() -> Component.literal("Origin: " + (data.originId().isEmpty() ? "None" : data.originId())
                + " | Created: " + data.characterCreated()), false);
        source.sendSuccess(() -> Component.literal("General Level: " + data.generalLevel()
                + " (" + data.generalXp() + "/" + nextGeneralXp + " XP)"
                + " | Class Points: " + data.availableClassPoints()), false);
        source.sendSuccess(() -> Component.literal(String.format("Mana: %.1f / %.1f | Magic Dmg: %.1f | Ranged Dmg: %.1f | Summon Dmg: %.1f | Max Summons: %.0f",
                data.currentMana(),
                maxMana,
                target.getAttributeValue(OrbisAttributes.MAGIC_DAMAGE),
                target.getAttributeValue(OrbisAttributes.RANGED_DAMAGE),
                target.getAttributeValue(OrbisAttributes.SUMMON_DAMAGE),
                target.getAttributeValue(OrbisAttributes.MAX_SUMMONS))), false);

        if (data.classes().isEmpty()) {
            source.sendSuccess(() -> Component.literal("Classes: none unlocked yet"), false);
        } else {
            for (Map.Entry<String, ClassProgress> entry : data.classes().entrySet()) {
                ClassProgress progress = entry.getValue();
                long nextClassXp = ProgressionMath.getRequiredClassXp(progress.level());
                source.sendSuccess(() -> Component.literal(" - " + entry.getKey() + ": Lv " + progress.level()
                        + " (" + progress.xp() + "/" + nextClassXp + " XP)"), false);
            }
        }
        return 1;
    }

    private static int addGeneralXp(CommandSourceStack source, ServerPlayer target, long amount) {
        CharacterData updated = CharacterService.grantGeneralXp(target, amount);
        source.sendSuccess(() -> Component.translatable(
                "orbis.command.addxp.success",
                amount,
                target.getName(),
                updated.generalLevel()
        ), true);
        return 1;
    }

    private static int addClassXp(CommandSourceStack source, ServerPlayer target, String classId, long amount) {
        CharacterData updated = CharacterService.grantClassXp(target, classId, amount);
        String normalized = classId.contains(":") ? classId.toLowerCase() : "orbis:" + classId.toLowerCase();
        int classLevel = updated.getClassLevel(normalized);
        source.sendSuccess(() -> Component.translatable(
                "orbis.command.addclassxp.success",
                amount,
                normalized,
                target.getName(),
                classLevel
        ), true);
        return 1;
    }

    private static int setMana(CommandSourceStack source, ServerPlayer target, double amount) {
        CharacterData updated = CharacterService.setCurrentMana(target, amount);
        double maxMana = CharacterService.getMaxMana(target);
        source.sendSuccess(() -> Component.translatable(
                "orbis.command.setmana.success",
                target.getName(),
                String.format("%.1f", updated.currentMana()),
                String.format("%.1f", maxMana)
        ), true);
        return 1;
    }

    private static int dismissSummons(CommandSourceStack source, ServerPlayer target) {
        int removed = SummonManager.dismissAll(target);
        source.sendSuccess(() -> Component.translatable("orbis.command.summons.dismissed", removed, target.getName()), false);
        return 1;
    }

    private static int showQuests(CommandSourceStack source, ServerPlayer target) {
        QuestData data = QuestService.get(target);
        source.sendSuccess(() -> Component.translatable("orbis.command.quests.header", target.getName()), false);
        for (QuestDefinition quest : QuestRegistry.all()) {
            int progress = Math.min(quest.requiredCount(), data.getProgress(quest.id()));
            String state = data.isClaimed(quest.id())
                    ? "[Claimed]"
                    : (progress >= quest.requiredCount() ? "[Ready]" : "[In Progress]");
            source.sendSuccess(() -> Component.literal(" - ")
                    .append(Component.translatable(quest.titleKey()))
                    .append(Component.literal(": " + progress + "/" + quest.requiredCount() + " " + state)), false);
        }
        return 1;
    }

    private static int resetCharacter(CommandSourceStack source, ServerPlayer target) {
        CharacterService.reset(target);
        source.sendSuccess(() -> Component.translatable("orbis.command.reset.success", target.getName()), true);
        return 1;
    }
}
