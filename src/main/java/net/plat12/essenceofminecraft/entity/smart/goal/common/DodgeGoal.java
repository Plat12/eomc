package net.plat12.essenceofminecraft.entity.smart.goal.common;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;

import java.util.List;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class DodgeGoal extends SmartGoal {

    private IntSet noticed = new IntOpenHashSet();
    private long nextDodge;

    public DodgeGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
    }

    @Override
    protected boolean canStart() {
        return this.isValidTarget(this.mob.getTarget());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!this.mob.onGround() || this.getGameTime() < this.nextDodge) return;
        if (dodgeProjectiles()) {
            this.nextDodge = this.getGameTime() + this.getScaledTicks(new Lerpable(4, 2.5));
        } else if (this.ai.smartness() >= 2) {
            zigzagTowardsTarget();
        }
    }

    private boolean dodgeProjectiles() {
        List<Projectile> incoming = this.mob.level().getEntitiesOfClass(Projectile.class,
                this.mob.getBoundingBox().inflate(this.scaleWithSmartness(new Lerpable(5, 7))), this::isIncoming);
        IntSet previous = this.noticed;
        this.noticed = incoming.stream().map(Projectile::getId).collect(Collectors.toCollection(IntOpenHashSet::new));
        for (Projectile projectile : incoming) {
            if (previous.contains(projectile.getId())) continue;
            if (this.mob.getRandom().nextDouble() < this.scaleWithSmartness(new Lerpable(0.25, 0.5)) && sidestepProjectile(projectile)) return true;
        }
        return false;
    }

    private boolean isIncoming(Projectile projectile) {
        Vec3 movement = projectile.getDeltaMovement();
        Vec3 center = this.mob.getBoundingBox().getCenter();
        Vec3 offset = center.subtract(projectile.position());
        if (projectile.getOwner() == this.mob || movement.lengthSqr() == 0 || offset.dot(movement) <= 0
                || (projectile.tickCount > 1 && projectile.position().equals(projectile.oldPosition()))) return false;

        AABB area = this.mob.getBoundingBox().inflate(0.5);
        Vec3 start = projectile.position();
        Vec3 end = start.add(movement.normalize().scale(offset.length() + area.getSize()));
        return area.contains(start) || area.clip(start, end).isPresent();
    }

    private boolean sidestepProjectile(Projectile projectile) {
        Vec3 movement = projectile.getDeltaMovement().horizontal();
        if (movement.lengthSqr() == 0) return false;
        Vec3 direction = movement.normalize();
        Vec3 side = new Vec3(-direction.z, 0, direction.x);
        if (this.mob.position().subtract(projectile.position()).dot(side) < 0) {
            side = side.reverse();
        }
        if (!canStepTo(side)) {
            side = side.reverse();
            if (!canStepTo(side)) return false;
        }
        addMovement(side.scale(0.45));
        return true;
    }

    private void zigzagTowardsTarget() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || this.mob.getNavigation().isDone()
                || !((target.isUsingItem() && target.getUseItem().getItem() instanceof ProjectileWeaponItem)
                || target.isHolding(CrossbowItem::isCharged)) || !this.isWatchedBy(target)) return;
        int turn = Math.max(1, secondsToTicks(1));
        Vec3 direction = target.position().subtract(this.mob.position()).horizontal().normalize();
        Vec3 side = new Vec3(-direction.z, 0, direction.x).scale((this.getGameTime() + this.mob.getId()) / turn % 2 == 0 ? 1 : -1);
        if (!canStepTo(side)) return;
        BlockPos ground = this.mob.getBlockPosBelowThatAffectsMyMovement();
        double friction = this.mob.level().getBlockState(ground).getFriction(this.mob.level(), ground, this.mob) * 0.91;
        addMovement(side.scale(1.0 / turn * (1 - friction)));
    }

    private boolean canStepTo(Vec3 direction) {
        AABB area = this.mob.getBoundingBox().move(direction);
        return this.mob.level().noCollision(this.mob, area)
                && !this.mob.level().noCollision(this.mob, area.expandTowards(0, -this.mob.maxUpStep() - 1, 0));
    }

    private void addMovement(Vec3 movement) {
        this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(movement));
        this.mob.needsSync = true;
    }
}
