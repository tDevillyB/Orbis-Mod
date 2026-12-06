package com.orbis.rpg.summon.ai;

import com.orbis.rpg.summon.OrbisSummonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class SummonTargetHostileGoal extends TargetGoal {
    private static final double SEARCH_RANGE = 14.0D;
    private final OrbisSummonEntity summon;
    private LivingEntity targetEntity;

    public SummonTargetHostileGoal(OrbisSummonEntity summon) {
        super(summon, false);
        this.summon = summon;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = summon.getOwner();
        if (owner == null) {
            return false;
        }

        LivingEntity hurtBy = owner.getLastHurtByMob();
        if (isValidTarget(hurtBy)) {
            this.targetEntity = hurtBy;
            return true;
        }

        LivingEntity hurtTarget = owner.getLastHurtMob();
        if (isValidTarget(hurtTarget)) {
            this.targetEntity = hurtTarget;
            return true;
        }

        AABB searchBox = owner.getBoundingBox().inflate(SEARCH_RANGE);
        List<LivingEntity> hostiles = summon.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e instanceof Enemy && isValidTarget(e)
        );
        if (hostiles.isEmpty()) {
            return false;
        }

        hostiles.sort(Comparator.comparingDouble(e -> e.distanceToSqr(summon)));
        this.targetEntity = hostiles.getFirst();
        return true;
    }

    private boolean isValidTarget(LivingEntity candidate) {
        if (candidate == null || !candidate.isAlive() || candidate == summon) {
            return false;
        }
        if (!summon.canAttack(candidate)) {
            return false;
        }
        return canAttack(candidate, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.targetEntity);
        super.start();
    }
}
