package com.orbis.rpg.ability;

import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.network.OrbisNetwork;
import com.orbis.rpg.summon.OrbisEntities;
import com.orbis.rpg.summon.SummonManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class AbilityExecutor {
    private AbilityExecutor() {
    }

    public static boolean tryCast(ServerPlayer player, ResourceLocation abilityId) {
        CharacterData data = CharacterService.get(player);
        if (!data.characterCreated()) {
            return false;
        }

        Optional<AbilityDefinition> opt = AbilityRegistry.get(abilityId);
        if (opt.isEmpty()) {
            return false;
        }

        AbilityDefinition ability = opt.get();
        if (!ability.requiredClassId().isEmpty()) {
            boolean meetsClass = false;
            for (String classOption : ability.requiredClassId().split("\\|")) {
                if (data.getClassLevel(classOption.trim()) >= ability.requiredClassLevel()) {
                    meetsClass = true;
                    break;
                }
            }
            if (!meetsClass) {
                player.displayClientMessage(
                        Component.translatable("message.orbis.ability.locked", ability.requiredClassLevel()),
                        true
                );
                return false;
            }
        }

        int remaining = AbilityCooldowns.getRemainingTicks(player, ability.id());
        if (remaining > 0) {
            player.displayClientMessage(
                    Component.translatable("message.orbis.ability.cooldown", String.format("%.1f", remaining / 20.0D)),
                    true
            );
            return false;
        }

        if (ability.manaCost() > 0.0D && data.currentMana() < ability.manaCost()) {
            player.displayClientMessage(
                    Component.translatable("message.orbis.ability.no_mana", Math.round(ability.manaCost())),
                    true
            );
            return false;
        }

        boolean executed = executeEffect(player, ability);
        if (!executed) {
            return false;
        }

        if (ability.manaCost() > 0.0D) {
            CharacterService.setCurrentMana(player, data.currentMana() - ability.manaCost());
        }
        AbilityCooldowns.setCooldown(player, ability.id(), ability.cooldownTicks());
        OrbisNetwork.sendCooldownSync(player, ability.id(), ability.cooldownTicks());
        return true;
    }

    private static boolean executeEffect(ServerPlayer player, AbilityDefinition ability) {
        String path = ability.id().getPath();
        return switch (path) {
            case "cleave" -> castCleave(player, ability);
            case "piercing_volley" -> castPiercingVolley(player, ability);
            case "arcane_bolt" -> castArcaneBolt(player, ability);
            case "flame_nova" -> castFlameNova(player, ability);
            case "summon_wisp" -> SummonManager.spawnSummon(player, OrbisEntities.ARCANE_WISP.get(), 1200);
            case "summon_sentinel" -> SummonManager.spawnSummon(player, OrbisEntities.IRON_SENTINEL.get(), 1800);
            case "rune_slash" -> castRuneSlash(player, ability);
            case "seismic_slam" -> castSeismicSlam(player, ability);
            case "void_cataclysm" -> castVoidCataclysm(player, ability);
            default -> false;
        };
    }

    private static boolean castCleave(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double attackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float damage = (float) (ability.basePower() + attackDamage * 0.85D);

        Vec3 look = player.getLookAngle().normalize();
        Vec3 center = player.position().add(look.scale(1.8D)).add(0.0D, 1.0D, 0.0D);
        AABB area = new AABB(center, center).inflate(2.4D);

        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                target -> target != player && target.isAlive() && !player.isAlliedTo(target)
        );

        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            Vec3 knock = target.position().subtract(player.position()).normalize().scale(0.55D);
            target.push(knock.x, 0.25D, knock.z);
        }

        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 3, 0.4D, 0.2D, 0.4D, 0.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.9F);
        return true;
    }

    private static boolean castPiercingVolley(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double rangedBonus = player.getAttributeValue(OrbisAttributes.RANGED_DAMAGE);
        double baseArrowDamage = ability.basePower() + rangedBonus * 0.65D;

        float[] yawOffsets = new float[]{-8.0F, 0.0F, 8.0F};
        for (float yawOffset : yawOffsets) {
            Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), null);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOffset, 0.0F, 2.8F, 0.5F);
            arrow.setBaseDamage(baseArrowDamage * 0.45D);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            level.addFreshEntity(arrow);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }

    private static boolean castArcaneBolt(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double magicDamage = player.getAttributeValue(OrbisAttributes.MAGIC_DAMAGE);
        float totalDamage = (float) (ability.basePower() + magicDamage * 1.1D);

        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        double range = 22.0D;
        Vec3 maxEnd = start.add(dir.scale(range));

        HitResult blockHit = level.clip(new ClipContext(start, maxEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? maxEnd : blockHit.getLocation();

        LivingEntity hitEntity = null;
        double closestDist = start.distanceTo(end);
        AABB searchBox = new AABB(start, end).inflate(1.2D);
        for (LivingEntity candidate : level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e != player && e.isAlive() && !player.isAlliedTo(e)
        )) {
            Optional<Vec3> hitPoint = candidate.getBoundingBox().inflate(0.45D).clip(start, end);
            if (hitPoint.isPresent()) {
                double dist = start.distanceTo(hitPoint.get());
                if (dist < closestDist) {
                    closestDist = dist;
                    hitEntity = candidate;
                    end = hitPoint.get();
                }
            }
        }

        double distance = start.distanceTo(end);
        int steps = Math.max(4, (int) (distance * 2.5D));
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / (double) steps;
            Vec3 point = start.lerp(end, t);
            level.sendParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }

        if (hitEntity != null) {
            hitEntity.hurt(player.damageSources().indirectMagic(player, player), totalDamage);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, end.x, end.y, end.z, 12, 0.25D, 0.25D, 0.25D, 0.1D);
        } else {
            level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 8, 0.2D, 0.2D, 0.2D, 0.05D);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.35F);
        return true;
    }

    private static boolean castFlameNova(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double magicDamage = player.getAttributeValue(OrbisAttributes.MAGIC_DAMAGE);
        float totalDamage = (float) (ability.basePower() + magicDamage * 1.25D);

        double radius = 5.0D;
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                target -> target != player && target.isAlive() && !player.isAlliedTo(target)
        );

        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().indirectMagic(player, player), totalDamage);
            target.igniteForSeconds(4);
            Vec3 knock = target.position().subtract(player.position()).normalize().scale(0.65D);
            target.push(knock.x, 0.3D, knock.z);
        }

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0D * i) / 24.0D;
            double px = player.getX() + Math.cos(angle) * 2.5D;
            double pz = player.getZ() + Math.sin(angle) * 2.5D;
            level.sendParticles(ParticleTypes.FLAME, px, player.getY() + 0.8D, pz, 2, 0.2D, 0.15D, 0.2D, 0.08D);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.85F);
        return true;
    }

    private static boolean castRuneSlash(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double attackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double magicDamage = player.getAttributeValue(OrbisAttributes.MAGIC_DAMAGE);
        float totalDamage = (float) (ability.basePower() + attackDamage * 0.65D + magicDamage * 0.9D);

        Vec3 start = player.getEyePosition().add(0.0D, -0.25D, 0.0D);
        Vec3 dir = player.getLookAngle().normalize();
        double waveRange = 8.0D;
        Vec3 end = start.add(dir.scale(waveRange));

        AABB sweepBounds = new AABB(start, end).inflate(1.6D);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                sweepBounds,
                target -> target != player && target.isAlive() && !player.isAlliedTo(target)
        );

        for (LivingEntity target : targets) {
            Vec3 toTarget = target.getEyePosition().subtract(start);
            double along = toTarget.dot(dir);
            if (along >= -0.5D && along <= waveRange + 0.8D) {
                Vec3 closestPoint = start.add(dir.scale(Math.max(0.0D, along)));
                if (target.getEyePosition().distanceToSqr(closestPoint) <= 2.2D * 2.2D) {
                    target.hurt(player.damageSources().indirectMagic(player, player), totalDamage);
                    target.push(dir.x * 0.55D, 0.25D, dir.z * 0.55D);
                }
            }
        }

        for (int i = 1; i <= 12; i++) {
            Vec3 p = start.lerp(end, i / 12.0D);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, 0.25D, 0.15D, 0.25D, 0.02D);
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.3F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.1F);
        return true;
    }

    private static boolean castSeismicSlam(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double attackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float totalDamage = (float) (ability.basePower() + attackDamage * 1.15D);

        AABB area = player.getBoundingBox().inflate(4.5D);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                target -> target != player && target.isAlive() && !player.isAlliedTo(target)
        );

        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), totalDamage);
            Vec3 away = target.position().subtract(player.position());
            Vec3 dir = away.lengthSqr() > 0.01D ? away.normalize().scale(0.65D) : Vec3.ZERO;
            target.push(dir.x, 0.55D, dir.z);
        }

        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.3D, player.getZ(), 4, 1.5D, 0.2D, 1.5D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.4D, player.getZ(), 24, 2.0D, 0.2D, 2.0D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    private static boolean castVoidCataclysm(ServerPlayer player, AbilityDefinition ability) {
        ServerLevel level = player.serverLevel();
        double magicDamage = player.getAttributeValue(OrbisAttributes.MAGIC_DAMAGE);
        float totalDamage = (float) (ability.basePower() + magicDamage * 1.35D);

        Vec3 start = player.getEyePosition();
        Vec3 maxEnd = start.add(player.getLookAngle().normalize().scale(18.0D));
        HitResult blockHit = level.clip(new ClipContext(start, maxEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 center = blockHit.getType() == HitResult.Type.MISS ? maxEnd : blockHit.getLocation();

        AABB area = new AABB(center, center).inflate(4.8D);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                target -> target != player && target.isAlive() && !player.isAlliedTo(target)
        );

        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().indirectMagic(player, player), totalDamage);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
            Vec3 pull = center.subtract(target.position()).normalize().scale(0.6D);
            target.push(pull.x, 0.25D, pull.z);
        }

        level.sendParticles(ParticleTypes.PORTAL, center.x, center.y + 0.6D, center.z, 40, 1.6D, 1.0D, 1.6D, 0.15D);
        level.sendParticles(ParticleTypes.WITCH, center.x, center.y + 0.6D, center.z, 24, 1.8D, 0.8D, 1.8D, 0.06D);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 0.65F);
        return true;
    }
}
