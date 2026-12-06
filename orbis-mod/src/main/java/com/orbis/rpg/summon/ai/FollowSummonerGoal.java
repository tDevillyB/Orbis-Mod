package com.orbis.rpg.summon.ai;

import com.orbis.rpg.summon.OrbisSummonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class FollowSummonerGoal extends Goal {
    private final OrbisSummonEntity summon;
    private final double speedModifier;
    private final float startDistance;
    private final float stopDistance;
    private int timeToRecalcPath;

    public FollowSummonerGoal(OrbisSummonEntity summon, double speedModifier, float startDistance, float stopDistance) {
        this.summon = summon;
        this.speedModifier = speedModifier;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = summon.getOwner();
        if (owner == null || owner.isSpectator() || summon.level() != owner.level()) {
            return false;
        }
        if (summon.getTarget() != null && summon.getTarget().isAlive()) {
            return false;
        }
        return summon.distanceToSqr(owner) >= (double) (startDistance * startDistance);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity owner = summon.getOwner();
        if (owner == null || summon.getNavigation().isDone() || summon.level() != owner.level()) {
            return false;
        }
        if (summon.getTarget() != null && summon.getTarget().isAlive()) {
            return false;
        }
        return summon.distanceToSqr(owner) > (double) (stopDistance * stopDistance);
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
    }

    @Override
    public void stop() {
        summon.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity owner = summon.getOwner();
        if (owner == null) {
            return;
        }
        summon.getLookControl().setLookAt(owner, 10.0F, (float) summon.getMaxHeadXRot());
        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = 10;
            summon.getNavigation().moveTo(owner, speedModifier);
        }
    }
}
