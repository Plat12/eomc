package net.plat12.essenceofminecraft.entity.smart.goal.ranged;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.SmartBehaviour;
import net.plat12.essenceofminecraft.entity.smart.goal.ShieldGoal;

public class PatientShotGoal extends ShieldGoal {
    private static final int DRAW_TICKS = 20;

    public PatientShotGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
    }

    @Override
    protected double getStartDistance() {
        return 15;
    }

    @Override
    protected boolean canStart() {
        return canShoot() && super.canStart() && this.mob.getSensing().hasLineOfSight(this.prey);
    }

    private boolean canShoot() {
        return !this.mob.isOnFire() && SmartBehaviour.usesRangedWeapon(this.mob);
    }

    @Override
    public boolean canContinueToUse() {
        return canShoot() && super.canContinueToUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        super.start();
        startAttacking(this.mob, this.prey);
        this.mob.setAggressive(true);
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
        loadWeapon();
        if (this.canCircle() && this.canSearch()) {
            this.circleAroundPrey(Math.min(this.mob.distanceTo(this.prey), 8));
        }
    }

    private InteractionHand getWeaponHand() {
        return SmartBehaviour.isRangedWeapon(this.mob.getMainHandItem()) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    private void loadWeapon() {
        InteractionHand hand = getWeaponHand();
        ItemStack weapon = this.mob.getItemInHand(hand);
        boolean crossbow = weapon.getItem() instanceof CrossbowItem;
        if (this.mob.isUsingItem()) {
            if (crossbow && this.mob.getTicksUsingItem() >= CrossbowItem.getChargeDuration(weapon, this.mob)) {
                this.mob.releaseUsingItem();
                setCharging(false);
            }
        } else if (!crossbow || !CrossbowItem.isCharged(weapon)) {
            this.mob.startUsingItem(hand);
            setCharging(crossbow);
        }
    }

    private void setCharging(boolean charging) {
        if (this.mob instanceof CrossbowAttackMob crossbowMob) {
            crossbowMob.setChargingCrossbow(charging);
        }
    }

    @Override
    public void stop() {
        ItemStack weapon = this.mob.getItemInHand(getWeaponHand());
        int drawTicks = this.mob.getTicksUsingItem();
        boolean loaded = weapon.getItem() instanceof CrossbowItem ? CrossbowItem.isCharged(weapon) : drawTicks >= DRAW_TICKS;
        this.mob.stopUsingItem();
        setCharging(false);
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
        if (this.isValidTarget(this.prey)) {
            startAttacking(this.mob, this.prey);
            if (loaded && SmartBehaviour.usesRangedWeapon(this.mob) && this.mob.hasLineOfSight(this.prey)
                    && this.mob instanceof RangedAttackMob shooter) {
                shooter.performRangedAttack(this.prey, BowItem.getPowerForTime(Math.max(drawTicks, DRAW_TICKS)));
            }
        }
        super.stop();
    }
}
