package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class HitAndRunGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private int lastHit;
    private long endTime;
    private long nextUse;

    public HitAndRunGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        int hit = this.mob.getLastHurtMobTimestamp();
        if (hit == this.lastHit) return false;
        this.lastHit = hit;
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || this.mob.getLastHurtMob() != target
                || this.mob.getRandom().nextDouble() >= this.scaleWithSmartness(new Lerpable(0.5, 0.9))
                || !this.planAway(target, 4)) return false;
        this.prey = target;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.getGameTime() >= this.endTime || !this.isValidTarget(this.prey) || this.mob.hurtTime > 0) return false;
        return !this.mob.getNavigation().isDone() || (this.ai.smartness() >= 3 && this.prey instanceof Player player
                && player.getAttackStrengthScale(0) > 0.5);
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(1, 2));
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(1);
        this.resumeAttack(this.prey);
        this.prey = null;
    }
}
