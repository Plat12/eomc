package net.plat12.essenceofminecraft.entity.smart.goal.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class TrackGoal extends SmartGoal {

    private @Nullable LivingEntity quarry;
    private Vec3 lastSeen = Vec3.ZERO;
    private Vec3 lastMovement = Vec3.ZERO;
    private Vec3 destination = Vec3.ZERO;
    private boolean searching;
    private long endTime;

    public TrackGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (target != null) {
            if (this.mob.getSensing().hasLineOfSight(target)) {
                this.quarry = target;
                this.lastSeen = target.position();
                this.lastMovement = target.getKnownMovement().horizontal();
            }
            return false;
        }
        if (this.isValidTarget(this.quarry) && !this.mob.getSensing().hasLineOfSight(this.quarry) && planTravelToQuarry()) return true;
        this.quarry = null;
        return false;
    }

    private boolean planTravelToQuarry() {
        if (this.ai.smartness() >= 2) {
            Vec3 guess = this.lastSeen.add(this.lastMovement.scale(this.getScaledTicks(new Lerpable(1.5, 3))));
            if (this.planMove(guess)) {
                this.destination = guess;
                return true;
            }
        }
        this.destination = this.lastSeen;
        return this.planMove(this.lastSeen);
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.getTarget() == null && this.getGameTime() < this.endTime && this.isValidTarget(this.quarry)
                && !this.mob.getSensing().hasLineOfSight(this.quarry);
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        if (this.ai.smartness() >= 3) {
            this.findAllies(16, ModTags.Entities.CAN_TRACK).stream()
                    .filter(ally -> ally.getTarget() == null && !ally.isPassenger())
                    .limit(4)
                    .forEach(ally -> sendAllyTo(ally, this.destination));
        }
        this.searching = false;
        this.endTime = this.getGameTime() + secondsToTicks(15);
    }

    @Override
    public void tick() {
        if (!this.mob.getNavigation().isDone()) return;
        if (!this.searching) {
            this.searching = true;
            this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(4, 10));
        }
        if (!this.canSearch()) return;
        Vec3 pos = LandRandomPos.getPos(this.mob, 6, SEARCH_HEIGHT);
        if (pos != null) {
            this.moveTo(pos);
        }
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.quarry = null;
    }
}
