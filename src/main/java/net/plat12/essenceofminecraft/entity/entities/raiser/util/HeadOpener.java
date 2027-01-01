package net.plat12.essenceofminecraft.entity.entities.raiser.util;

import net.minecraft.util.Mth;

public class HeadOpener {
    private static final double SPRING_STRENGTH = 0.15;
    private static final double DAMPING = 0.7;
    private static final double PUSH_DECAY = 0.85;
    private double currentOpenness = 0.0;
    private double oldOpenness = 0.0;
    private double targetOpenness = 0.0;
    private double restingOpenness = 0.0;
    private double velocity = 0.0;
    private double pushAmount = 0.0;

    public void open(double amount) {
        this.pushAmount += amount;
        this.pushAmount = Math.clamp(this.pushAmount, -1.0, 1.0);
    }

    public void close(double amount) {
        open(-amount);
    }

    public void tick() {
        oldOpenness = currentOpenness;
        if (Math.abs(pushAmount) > 0.001) {
            pushAmount *= PUSH_DECAY;
        } else {
            pushAmount = 0.0;
        }

        targetOpenness = Math.clamp(restingOpenness + pushAmount, 0.0, 1.0);

        double displacement = targetOpenness - currentOpenness;
        double springForce = displacement * SPRING_STRENGTH;

        velocity += springForce;
        velocity *= DAMPING;

        currentOpenness += velocity;

        currentOpenness = Math.clamp(currentOpenness, 0.0, 1.0);

        if (Math.abs(displacement) < 0.001 && Math.abs(velocity) < 0.001) {
            currentOpenness = targetOpenness;
            velocity = 0.0;
        }
    }

    public double getOpenness() {
        return currentOpenness;
    }
    public double getOpenness(double partialTick) {
        return Mth.lerp(partialTick, oldOpenness, currentOpenness);
    }

    public void reset() {
        this.currentOpenness = 0.0;
        this.targetOpenness = 0.0;
        this.restingOpenness = 0.0;
        this.velocity = 0.0;
        this.pushAmount = 0.0;
    }

    public double getRestingOpenness() {
        return restingOpenness;
    }

    public void setRestingOpenness(double openness) {
        this.restingOpenness = Math.clamp(openness, 0.0, 1.0);
        this.targetOpenness = this.restingOpenness;
    }
}
