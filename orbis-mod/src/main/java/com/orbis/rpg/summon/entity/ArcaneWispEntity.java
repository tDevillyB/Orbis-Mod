package com.orbis.rpg.summon.entity;

import com.orbis.rpg.summon.OrbisSummonEntity;
import com.orbis.rpg.summon.ai.FollowSummonerGoal;
import com.orbis.rpg.summon.ai.SummonTargetHostileGoal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ArcaneWispEntity extends OrbisSummonEntity {
    public ArcaneWispEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.5D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ArcaneWispBoltGoal(this));
        this.goalSelector.addGoal(3, new FollowSummonerGoal(this, 1.2D, 6.0F, 2.5F));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new SummonTargetHostileGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.tickCount % 4 == 0) {
            this.level().addParticle(
                    ParticleTypes.WITCH,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.3D,
                    this.getY() + 0.35D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.3D,
                    0.0D,
                    0.02D,
                    0.0D
            );
        }
    }

    private static class ArcaneWispBoltGoal extends Goal {
        private final ArcaneWispEntity wisp;
        private int cooldownTicks;

        ArcaneWispBoltGoal(ArcaneWispEntity wisp) {
            this.wisp = wisp;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = wisp.getTarget();
            return target != null && target.isAlive() && wisp.canAttack(target);
        }

        @Override
        public void tick() {
            LivingEntity target = wisp.getTarget();
            if (target == null) {
                return;
            }

            wisp.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSqr = wisp.distanceToSqr(target);

            if (distSqr > 10.0D * 10.0D) {
                wisp.getNavigation().moveTo(target, 1.25D);
            } else if (distSqr < 3.5D * 3.5D) {
                wisp.getNavigation().stop();
            } else {
                wisp.getNavigation().moveTo(target, 0.9D);
            }

            if (cooldownTicks > 0) {
                cooldownTicks--;
                return;
            }

            if (distSqr <= 14.0D * 14.0D && wisp.hasLineOfSight(target) && wisp.level() instanceof ServerLevel serverLevel) {
                Vec3 start = wisp.getEyePosition();
                Vec3 end = target.getEyePosition();
                for (int i = 1; i <= 8; i++) {
                    Vec3 p = start.lerp(end, i / 8.0D);
                    serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, p.x, p.y, p.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
                }
                target.hurt(wisp.damageSources().indirectMagic(wisp, wisp.getOwner()), wisp.getTotalSummonDamage());
                serverLevel.playSound(null, wisp.getX(), wisp.getY(), wisp.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.NEUTRAL, 0.7F, 1.4F);
                cooldownTicks = 28;
            }
        }
    }
}
