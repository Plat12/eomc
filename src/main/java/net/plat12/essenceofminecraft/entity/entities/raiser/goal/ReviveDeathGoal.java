package net.plat12.essenceofminecraft.entity.entities.raiser.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.Death;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.EnumSet;
import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;

public class ReviveDeathGoal extends Goal {
    public static final int REVIVE_DURATION = 40;
    private static final int MAX_STUCK_TICKS = 100;
    private static final int MAX_NO_LOS_TICKS = 120;
    private static final double REVIVE_RANGE = 12;
    private final RaiserEntity raiser;
    private final double speedModifier;
    private Death targetDeath;
    private BlockPos revivePosition;
    private int stuckTicks;
    private int timeToRecalcPath;
    private int revivingTicks;
    private int noLineOfSightTicks;
    private boolean isReviving;


    public ReviveDeathGoal(RaiserEntity raiser, double speedModifier) {
        this.raiser = raiser;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean canUse() {
        if (this.raiser.isStaggered() || this.raiser.getDeathCount() == 0) {
            return false;
        }

        Optional<Death> nextDeath = this.raiser.chooseNextDeath();
        if (nextDeath.isEmpty()) {
            return false;
        }

        this.targetDeath = nextDeath.get();
        this.revivePosition = BlockPos.containing(targetDeath.location());

        return true;
    }

    private boolean hasLineOfSightToPosition(BlockPos pos) {
        return ModUtils.hasLineOfSight(raiser.level(), raiser, Vec3.atCenterOf(pos));
    }

    @Override
    public boolean canContinueToUse() {
        if (this.targetDeath == null || this.revivePosition == null || this.raiser.isStaggered()) {
            return false;
        }

        if (stuckTicks > MAX_STUCK_TICKS) {
            return false;
        }

        if (isReviving) {
            return revivingTicks < REVIVE_DURATION;
        }

        return this.noLineOfSightTicks <= MAX_NO_LOS_TICKS;
    }

    @Override
    public void start() {
        this.stuckTicks = 0;
        this.revivingTicks = 0;
        this.noLineOfSightTicks = 0;
        this.isReviving = false;
        if (revivePosition != null) {
            recalculatePath();
        }
    }

    private void recalculatePath() {
        boolean foundPath = this.raiser.getNavigation().moveTo(
                this.revivePosition.getX(), this.revivePosition.getY(), this.revivePosition.getZ(), this.speedModifier);
        this.timeToRecalcPath = this.adjustedTickDelay(foundPath ? 10 : 25);
    }

    @Override
    public void stop() {
        if (isReviving && revivingTicks >= REVIVE_DURATION) {
            if (targetDeath != null) {
                raiser.revive(targetDeath);
            }
        } else if ((stuckTicks > MAX_STUCK_TICKS && targetDeath != null) || (noLineOfSightTicks > MAX_NO_LOS_TICKS
                && targetDeath != null)) {
            raiser.forget(targetDeath);
        }

        this.targetDeath = null;
        this.revivePosition = null;
        this.stuckTicks = 0;
        this.revivingTicks = 0;
        this.noLineOfSightTicks = 0;
        this.isReviving = false;
        this.raiser.setReviving(false);
        raiser.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (revivePosition == null) {
            return;
        }

        boolean canSeeDeath = false;
        if (!isReviving) {
            canSeeDeath = hasLineOfSightToPosition(this.revivePosition);
            if (canSeeDeath) {
                noLineOfSightTicks = 0;
            } else {
                noLineOfSightTicks++;
            }
        }

        raiser.getLookControl().setLookAt(Vec3.atBottomCenterOf(revivePosition).add(0, 1.8, 0));

        if (!isReviving && raiser.distanceToSqr(Vec3.atCenterOf(revivePosition)) <= (REVIVE_RANGE * REVIVE_RANGE)
                && canSeeDeath) {
            isReviving = true;
            this.raiser.setReviving(true);
            raiser.getNavigation().stop();
        }

        if (isReviving) {
            tickWhileReviving((double) revivingTicks / REVIVE_DURATION);
            revivingTicks++;
        } else {
            this.timeToRecalcPath--;
            Path path = this.raiser.getNavigation().getPath();
            if (raiser.getNavigation().isDone()) {
                stuckTicks++;
                if (this.timeToRecalcPath <= 0) {
                    recalculatePath();
                }
            } else if (path != null && path.canReach()) {
                stuckTicks = 0;
            }
        }
    }

    private void tickWhileReviving(double progress) {
        int splineInterval = (int) Math.max(2, 10 - (progress * 8));

        if (revivingTicks % splineInterval == 0) {

            double splineSpeed = 0.2 + (progress * 0.4);

            int splineCount = 3 + (int) (progress * 7);

            int splineSpacing = (int) Math.max(1, 3 - (progress * 2));
            Vec3 targetPos = Vec3.atBottomCenterOf(revivePosition).add(doubleInRange(-0.5, 0.5, raiser.getRandom()), 1.5,
                    doubleInRange(-0.5, 0.5, raiser.getRandom()));
            float pitch = (float) Mth.lerp(progress, 0.7f, 1.3f);
            SoundHelper.sound(ModSounds.RAISER_REVIVE_CHARGE).withPitch(pitch).playFrom(this.raiser);
            raiser.undeadSpline(raiser.getBrainTop(), targetPos, splineSpeed, splineCount, splineSpacing);
        }
    }


}
