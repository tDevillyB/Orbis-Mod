package com.orbis.rpg.summon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public abstract class OrbisSummonEntity extends PathfinderMob implements OwnableEntity {
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(OrbisSummonEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_BONUS_DAMAGE =
            SynchedEntityData.defineId(OrbisSummonEntity.class, EntityDataSerializers.FLOAT);

    private int remainingLifeTicks = 1200;

    protected OrbisSummonEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_BONUS_DAMAGE, 0.0F);
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID ownerUuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(ownerUuid));
    }

    public float getBonusSummonDamage() {
        return this.entityData.get(DATA_BONUS_DAMAGE);
    }

    public void setBonusSummonDamage(float bonusDamage) {
        this.entityData.set(DATA_BONUS_DAMAGE, Math.max(0.0F, bonusDamage));
    }

    public void setRemainingLifeTicks(int ticks) {
        this.remainingLifeTicks = Math.max(20, ticks);
    }

    public int getRemainingLifeTicks() {
        return remainingLifeTicks;
    }

    public float getTotalSummonDamage() {
        double base = this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return (float) (base + getBonusSummonDamage());
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        UUID ownerUuid = getOwnerUUID();
        if (ownerUuid == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getServer().getPlayerList().getPlayer(ownerUuid);
        if (entity instanceof LivingEntity living) {
            return living;
        }
        Entity inLevel = serverLevel.getEntity(ownerUuid);
        return inLevel instanceof LivingEntity living ? living : null;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        UUID ownerUuid = getOwnerUUID();
        if (ownerUuid != null) {
            if (ownerUuid.equals(other.getUUID())) {
                return true;
            }
            if (other instanceof OwnableEntity ownable && Objects.equals(ownerUuid, ownable.getOwnerUUID())) {
                return true;
            }
            LivingEntity owner = getOwner();
            if (owner != null && owner.isAlliedTo(other)) {
                return true;
            }
        }
        return super.isAlliedTo(other);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (isAlliedTo(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        UUID ownerUuid = getOwnerUUID();
        if (ownerUuid != null && source.getEntity() != null && ownerUuid.equals(source.getEntity().getUUID())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        UUID ownerUuid = getOwnerUUID();
        if (ownerUuid != null && (this.tickCount == 1 || this.tickCount % 40 == 0)) {
            SummonManager.trackExistingSummon(ownerUuid, this.getUUID());
        }

        if (remainingLifeTicks > 0) {
            remainingLifeTicks--;
            if (remainingLifeTicks <= 0) {
                despawnWithEffect(serverLevel);
                return;
            }
        }

        if (this.tickCount % 20 == 0) {
            LivingEntity owner = getOwner();
            if (owner instanceof ServerPlayer serverPlayer && serverPlayer.level() == serverLevel) {
                if (this.distanceToSqr(serverPlayer) > 24.0D * 24.0D) {
                    this.teleportTo(
                            serverPlayer.getX() + (this.random.nextDouble() - 0.5D) * 2.0D,
                            serverPlayer.getY(),
                            serverPlayer.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D
                    );
                }
            }
        }
    }

    public void despawnWithEffect(ServerLevel serverLevel) {
        serverLevel.sendParticles(
                ParticleTypes.POOF,
                this.getX(),
                this.getY() + this.getBbHeight() * 0.5D,
                this.getZ(),
                10,
                0.25D,
                0.25D,
                0.25D,
                0.02D
        );
        UUID ownerUuid = getOwnerUUID();
        this.discard();
        if (ownerUuid != null && serverLevel.getServer() != null) {
            ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(ownerUuid);
            if (owner != null) {
                SummonManager.syncCount(owner);
            }
        }
    }

    @Override
    public void die(DamageSource cause) {
        UUID ownerUuid = getOwnerUUID();
        super.die(cause);
        if (this.level() instanceof ServerLevel serverLevel && ownerUuid != null && serverLevel.getServer() != null) {
            ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(ownerUuid);
            if (owner != null) {
                SummonManager.syncCount(owner);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID ownerUuid = getOwnerUUID();
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
        tag.putFloat("BonusSummonDamage", getBonusSummonDamage());
        tag.putInt("RemainingLifeTicks", remainingLifeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwnerUUID(tag.getUUID("Owner"));
        }
        if (tag.contains("BonusSummonDamage")) {
            setBonusSummonDamage(tag.getFloat("BonusSummonDamage"));
        }
        if (tag.contains("RemainingLifeTicks")) {
            setRemainingLifeTicks(tag.getInt("RemainingLifeTicks"));
        }
    }
}
