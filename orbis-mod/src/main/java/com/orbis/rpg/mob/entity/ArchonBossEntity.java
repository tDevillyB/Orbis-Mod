package com.orbis.rpg.mob.entity;

import com.orbis.rpg.summon.OrbisEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class ArchonBossEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_PHASE_TWO =
            SynchedEntityData.defineId(ArchonBossEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    public ArchonBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 150;
        this.setPersistenceRequired();
        this.bossEvent.setProgress(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 260.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 10.5D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE_TWO, false);
    }

    public boolean isPhaseTwo() {
        return this.entityData.get(DATA_PHASE_TWO);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ArchonSpellcastingGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            if (this.tickCount % 3 == 0) {
                this.level().addParticle(
                        isPhaseTwo() ? ParticleTypes.FLAME : ParticleTypes.WITCH,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.1D,
                        this.getY() + 1.0D + this.random.nextDouble() * 1.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.1D,
                        0.0D, 0.03D, 0.0D
                );
            }
            return;
        }

        float healthRatio = this.getHealth() / this.getMaxHealth();
        this.bossEvent.setProgress(Math.max(0.0F, Math.min(1.0F, healthRatio)));

        if (!isPhaseTwo() && healthRatio <= 0.5F && this.isAlive()) {
            this.entityData.set(DATA_PHASE_TWO, true);
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
            this.bossEvent.setName(Component.translatable("entity.orbis.archon_boss.phase2"));
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.2D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9F, 1.2F);
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    private static class ArchonSpellcastingGoal extends Goal {
        private final ArchonBossEntity archon;
        private int burstCooldown = 60;
        private int summonCooldown = 180;

        ArchonSpellcastingGoal(ArchonBossEntity archon) {
            this.archon = archon;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = archon.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = archon.getTarget();
            if (target == null || !(archon.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            archon.getLookControl().setLookAt(target, 30.0F, 30.0F);

            if (burstCooldown > 0) {
                burstCooldown--;
            }
            if (summonCooldown > 0) {
                summonCooldown--;
            }

            if (burstCooldown <= 0 && archon.distanceToSqr(target) <= 22.0D * 22.0D) {
                castArcaneShockwaveOrBolt(serverLevel, target);
                burstCooldown = archon.isPhaseTwo() ? 48 : 75;
            }

            if (summonCooldown <= 0) {
                int nearbyMinions = serverLevel.getEntitiesOfClass(
                        Monster.class,
                        archon.getBoundingBox().inflate(20.0D),
                        m -> m instanceof ShadowStalkerEntity || m instanceof RunicGolemEntity
                ).size();

                if (nearbyMinions < 2) {
                    ShadowStalkerEntity minion = OrbisEntities.SHADOW_STALKER.get().create(serverLevel);
                    if (minion != null) {
                        double angle = archon.random.nextDouble() * Math.PI * 2.0D;
                        minion.moveTo(
                                archon.getX() + Math.cos(angle) * 2.8D,
                                archon.getY(),
                                archon.getZ() + Math.sin(angle) * 2.8D,
                                archon.getYRot(),
                                0.0F
                        );
                        minion.setTarget(target);
                        serverLevel.addFreshEntity(minion);
                        serverLevel.sendParticles(ParticleTypes.PORTAL, minion.getX(), minion.getY() + 0.8D, minion.getZ(), 18, 0.3D, 0.5D, 0.3D, 0.1D);
                    }
                }
                summonCooldown = archon.isPhaseTwo() ? 180 : 260;
            }
        }

        private void castArcaneShockwaveOrBolt(ServerLevel serverLevel, LivingEntity target) {
            double distSqr = archon.distanceToSqr(target);
            if (distSqr <= 5.5D * 5.5D) {
                AABB novaBox = archon.getBoundingBox().inflate(5.5D);
                List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                        LivingEntity.class,
                        novaBox,
                        e -> e != archon && e.isAlive() && !(e instanceof ShadowStalkerEntity) && !(e instanceof RunicGolemEntity)
                );
                float dmg = archon.isPhaseTwo() ? 10.0F : 7.5F;
                for (LivingEntity victim : victims) {
                    victim.hurt(archon.damageSources().indirectMagic(archon, archon), dmg);
                    Vec3 knock = victim.position().subtract(archon.position()).normalize().scale(0.8D);
                    victim.push(knock.x, 0.35D, knock.z);
                }
                serverLevel.sendParticles(ParticleTypes.END_ROD, archon.getX(), archon.getY() + 1.0D, archon.getZ(), 30, 2.2D, 0.4D, 2.2D, 0.05D);
                serverLevel.playSound(null, archon.getX(), archon.getY(), archon.getZ(),
                        SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.0F, 0.75F);
            } else if (archon.hasLineOfSight(target)) {
                Vec3 start = archon.getEyePosition();
                Vec3 end = target.getEyePosition();
                for (int i = 1; i <= 10; i++) {
                    Vec3 p = start.lerp(end, i / 10.0D);
                    serverLevel.sendParticles(archon.isPhaseTwo() ? ParticleTypes.FLAME : ParticleTypes.WITCH, p.x, p.y, p.z, 2, 0.05D, 0.05D, 0.05D, 0.01D);
                }
                target.hurt(archon.damageSources().indirectMagic(archon, archon), archon.isPhaseTwo() ? 9.0F : 6.5F);
                serverLevel.playSound(null, archon.getX(), archon.getY(), archon.getZ(),
                        SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.9F, 0.8F);
            }
        }
    }
}
