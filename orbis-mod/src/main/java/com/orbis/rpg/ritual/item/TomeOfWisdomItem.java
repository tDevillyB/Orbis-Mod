package com.orbis.rpg.ritual.item;

import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.character.ClassProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

public class TomeOfWisdomItem extends Item {
    private static final long GENERAL_XP_REWARD = 120L;
    private static final long CLASS_XP_REWARD = 60L;

    public TomeOfWisdomItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            CharacterData data = CharacterService.get(serverPlayer);
            if (!data.characterCreated()) {
                serverPlayer.displayClientMessage(Component.translatable("message.orbis.ritual.no_character"), true);
                return InteractionResultHolder.fail(stack);
            }

            CharacterService.grantGeneralXp(serverPlayer, GENERAL_XP_REWARD);

            String targetClass = data.classes().entrySet().stream()
                    .max(Map.Entry.comparingByValue((a, b) -> Integer.compare(a.level(), b.level())))
                    .map(Map.Entry::getKey)
                    .orElse("");
            if (!targetClass.isEmpty()) {
                CharacterService.grantClassXp(serverPlayer, targetClass, CLASS_XP_REWARD);
            }

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.ENCHANT,
                        serverPlayer.getX(),
                        serverPlayer.getY() + 1.0D,
                        serverPlayer.getZ(),
                        24,
                        0.4D,
                        0.5D,
                        0.4D,
                        0.15D
                );
            }
            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.85F, 1.25F);
            serverPlayer.displayClientMessage(
                    Component.translatable("message.orbis.tome_of_wisdom.used", GENERAL_XP_REWARD, CLASS_XP_REWARD),
                    true
            );
            return InteractionResultHolder.success(stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.orbis.tome_of_wisdom.desc", GENERAL_XP_REWARD, CLASS_XP_REWARD)
                .withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
