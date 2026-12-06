package com.orbis.rpg.mob.item;

import com.orbis.rpg.mob.entity.ArchonBossEntity;
import com.orbis.rpg.summon.OrbisEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ArchonSigilItem extends Item {
    public ArchonSigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            Vec3 forward = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            if (forward.lengthSqr() < 0.01D) {
                forward = new Vec3(0.0D, 0.0D, 1.0D);
            }
            forward = forward.normalize().scale(4.0D);
            BlockPos spawnPos = BlockPos.containing(player.getX() + forward.x, player.getY(), player.getZ() + forward.z);

            ArchonBossEntity boss = OrbisEntities.ARCHON_BOSS.get().create(serverLevel);
            if (boss == null) {
                return InteractionResultHolder.fail(stack);
            }
            boss.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.2D, spawnPos.getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);
            boss.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, null);
            boss.setTarget(player);
            serverLevel.addFreshEntity(boss);

            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, boss.getX(), boss.getY() + 1.0D, boss.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.END_ROD, boss.getX(), boss.getY() + 1.0D, boss.getZ(), 32, 0.8D, 1.0D, 0.8D, 0.08D);
            serverLevel.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                    SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.9F);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            player.displayClientMessage(Component.translatable("message.orbis.archon_summoned"), true);
            return InteractionResultHolder.success(stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.orbis.archon_sigil.desc").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
