package net.plat12.essenceofminecraft.entity.smart.goal.ranged;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.SmartBehaviour;
import org.jetbrains.annotations.Nullable;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class LeadShots {
    private static final double ARROW_DRAG = 0.99;

    public static void adjustShotForMovement(Projectile projectile) {
        if (!(projectile instanceof AbstractArrow) || !(projectile.getOwner() instanceof Mob shooter)) return;
        SmartAi ai = SmartAi.of(shooter);
        if (ai == null || ai.behaviour() != SmartBehaviour.LEAD_SHOTS || !ai.behaviour().isEnabled()) return;
        LivingEntity target = shooter.getTarget();
        if (target == null) return;

        Vec3 movement = projectile.getDeltaMovement();
        double speed = movement.length();
        double gravity = projectile.getGravity();
        Vec3 offset = target.getBoundingBox().getCenter().subtract(projectile.position());
        Vec3 lead = target.getKnownMovement().horizontal().scale(ai.scaleWithSmartness(new Lerpable(0.6, 1)));
        Vec3 direct = getAimDirection(offset, Vec3.ZERO, speed, gravity);
        Vec3 predicted = getAimDirection(offset, lead, speed, gravity);
        if (direct == null || predicted == null) return;

        double spread = 1 - ai.scaleWithSmartness(new Lerpable(0.3, 0.85));
        Vec3 newMovement = predicted.add(movement.subtract(direct).scale(spread)).normalize().scale(speed);
        projectile.setDeltaMovement(newMovement);
        projectile.setYRot((float) Math.toDegrees(Mth.atan2(newMovement.x, newMovement.z)));
        projectile.setXRot((float) Math.toDegrees(Mth.atan2(newMovement.y, newMovement.horizontalDistance())));
        projectile.yRotO = projectile.getYRot();
        projectile.xRotO = projectile.getXRot();
    }

    private static @Nullable Vec3 getAimDirection(Vec3 offset, Vec3 targetMovement, double speed, double gravity) {
        double maxTime = secondsToTicks(1.5);
        double horizontalSpeed = speed;
        Vec3 result = null;
        double time = 0;
        for (int i = 0; i < 8; i++) {
            Vec3 hit = offset.add(targetMovement.scale(Math.min(time, maxTime)));
            double distance = hit.horizontalDistance();
            double remaining = 1 - distance * (1 - ARROW_DRAG) / horizontalSpeed;
            if (distance == 0 || remaining <= 0) return null;
            time = Math.log(remaining) / Math.log(ARROW_DRAG);
            double travel = (1 - Math.pow(ARROW_DRAG, time)) / (1 - ARROW_DRAG);
            double vertical = (hit.y + gravity * (time - travel) / (1 - ARROW_DRAG)) / travel;
            double horizontalSqr = speed * speed - vertical * vertical;
            if (horizontalSqr <= 0) return null;
            horizontalSpeed = Math.sqrt(horizontalSqr);
            result = hit.horizontal().normalize().scale(horizontalSpeed).add(0, vertical, 0);
        }
        return result;
    }
}
