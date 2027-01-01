package net.plat12.essenceofminecraft.entity.entities.raiser.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;

public class HideBehindThrallGoal extends Goal {
    private static final int REPATH_INTERVAL = 10;
    private static final double THREAT_RANGE = 14;
    private static final double PANIC_RANGE = 5;
    private final RaiserEntity raiser;
    private final double speedModifier;
    private @Nullable Player threat;
    private @Nullable Mob thrall;
    private @Nullable Path path;
    private long nextScanTime;
    private int timeToRecalcPath;

    public HideBehindThrallGoal(RaiserEntity raiser, double speedModifier) {
        this.raiser = raiser;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long time = this.raiser.level().getGameTime();
        if (time < this.nextScanTime) {
            return false;
        }
        this.nextScanTime = time + 20;

        this.threat = this.raiser.level().getNearestPlayer(this.raiser.getX(), this.raiser.getY(), this.raiser.getZ(), THREAT_RANGE, true);
        if (this.threat == null || this.raiser.closerThan(this.threat, PANIC_RANGE) || !this.raiser.getSensing().hasLineOfSight(this.threat)) {
            return false;
        }

        this.thrall = this.raiser.getThralls(24).stream()
                .filter(this::isOnOurSide)
                .min(Comparator.comparingDouble(this.raiser::distanceToSqr))
                .orElse(null);
        if (this.thrall == null) {
            return false;
        }

        this.path = createHidingPath();
        return this.path != null && this.path.canReach();
    }

    private boolean isOnOurSide(Mob mob) {
        Vec3 toRaiser = this.raiser.position().subtract(this.threat.position());
        Vec3 toMob = mob.position().subtract(this.threat.position());
        return toRaiser.x * toMob.x + toRaiser.z * toMob.z > 0;
    }

    private @Nullable Path createHidingPath() {
        Vec3 toThrall = this.thrall.position().subtract(this.threat.position()).horizontal();
        double distance = Math.max(toThrall.length() + 3, 8);
        Vec3 offset = toThrall.normalize().scale(distance);
        return this.raiser.getNavigation().createPath(
                BlockPos.containing(this.threat.getX() + offset.x, this.thrall.getY(), this.threat.getZ() + offset.z), 1);
    }

    @Override
    public boolean canContinueToUse() {
        return this.threat != null && this.threat.isAlive() && !this.threat.isSpectator() && !this.threat.isCreative()
                && this.thrall != null && this.thrall.isAlive() && isOnOurSide(this.thrall)
                && this.raiser.closerThan(this.threat, THREAT_RANGE + 2) && !this.raiser.closerThan(this.threat, PANIC_RANGE);
    }

    @Override
    public void start() {
        this.raiser.getNavigation().moveTo(this.path, this.speedModifier);
        this.timeToRecalcPath = this.adjustedTickDelay(REPATH_INTERVAL);
    }

    @Override
    public void stop() {
        this.threat = null;
        this.thrall = null;
        this.path = null;
        this.raiser.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.raiser.getLookControl().setLookAt(this.threat, 30.0F, this.raiser.getMaxHeadXRot());
        if (--this.timeToRecalcPath > 0) {
            return;
        }
        this.timeToRecalcPath = this.adjustedTickDelay(REPATH_INTERVAL);
        this.path = createHidingPath();
        if (this.path != null && this.path.canReach()) {
            this.raiser.getNavigation().moveTo(this.path, this.speedModifier);
        }
    }
}
