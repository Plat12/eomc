package net.plat12.essenceofminecraft.entity.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ThrallAssistGoal extends TargetGoal {
    private static final TargetingConditions CONDITIONS = TargetingConditions.forCombat()
            .ignoreLineOfSight().ignoreInvisibilityTesting();
    private int lastAttackTime = -1;
    private int lastThreatTime = -1;
    private @Nullable LivingEntity nextTarget;

    public ThrallAssistGoal(Mob thrall) {
        super(thrall, false);
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = Owner.getOwner(this.mob);
        return owner != null && (findVictimOf(owner) || findAttackerOf(owner));
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity owner = Owner.getOwner(this.mob);
        if (owner == null) {
            return false;
        }
        if (findVictimOf(owner)) {
            attackAssistTarget();
        }
        return super.canContinueToUse();
    }

    @Override
    public void start() {
        attackAssistTarget();
        super.start();
    }

    private boolean findVictimOf(LivingEntity owner) {
        int time = owner.getLastHurtMobTimestamp();
        if (time == this.lastAttackTime || !isRecent(owner, time) || !isValidTarget(owner.getLastHurtMob())) {
            return false;
        }
        this.lastAttackTime = time;
        this.nextTarget = owner.getLastHurtMob();
        return true;
    }

    private boolean findAttackerOf(LivingEntity owner) {
        int time = owner.getLastHurtByMobTimestamp();
        if (time == this.lastThreatTime || !isRecent(owner, time) || !isValidTarget(owner.getLastHurtByMob())) {
            return false;
        }
        this.lastThreatTime = time;
        this.nextTarget = owner.getLastHurtByMob();
        return true;
    }

    private static boolean isRecent(LivingEntity owner, int time) {
        return owner.tickCount - time <= 100;
    }

    private boolean isValidTarget(@Nullable LivingEntity target) {
        return target != null && this.mob.closerThan(target, this.getFollowDistance()) && this.canAttack(target, CONDITIONS);
    }

    private void attackAssistTarget() {
        LivingEntity target = this.nextTarget;
        this.nextTarget = null;
        if (target == null || target == this.mob.getTarget()) {
            return;
        }
        this.mob.setTarget(target);
        Brain<?> brain = this.mob.getBrain();
        brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        brain.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, target.getUUID(), 600);
        brain.setMemory(MemoryModuleType.ATTACK_TARGET, target);
    }
}
