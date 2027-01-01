package net.plat12.essenceofminecraft.util.spline.generators;

import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ArcSpline implements SplineGenerator {

    private static final double CHARGE_BACK_DISTANCE = 0.25;
    private static final double CHARGE_BACK_POSITION = 0.15;
    private static final double STRIKE_ACCELERATION = 0.65;
    private static final double LATERAL_CURL = 0.35;
    private static final double VARIANCE = 0.2;

    private double chargeBackDistance;
    private double lateralCurl;

    @Override
    public List<Vec3> generatePathNodes(Vec3 start, Vec3 end, int nodeCount, Random random) {
        if (nodeCount < 2) {
            return List.of(start, end);
        }

        chargeBackDistance = randomize(CHARGE_BACK_DISTANCE, random);
        lateralCurl = randomize(LATERAL_CURL, random);

        return generateChargePath(start, end, nodeCount, random);
    }

    private double randomize(double base, Random random) {
        return random.nextDouble(base * (1 - VARIANCE), base * (1 + VARIANCE));
    }

    private List<Vec3> generateChargePath(Vec3 start, Vec3 end, int nodeCount, Random random) {
        List<Vec3> controlPoints = new ArrayList<>();

        Vec3 direction = end.subtract(start);
        double totalDistance = direction.length();
        Vec3 forwardDir = direction.normalize();

        Vec3 up = new Vec3(0, 1, 0);
        Vec3 right = forwardDir.cross(up);
        if (right.lengthSqr() < 0.01) {
            right = new Vec3(1, 0, 0);
        }
        right = right.normalize();

        double curlAngle = random.nextDouble() * Math.PI;

        Vec3 curlDirection = right.scale(Math.cos(curlAngle))
                .add(up.scale(Math.abs(Math.sin(curlAngle))));

        for (int i = 0; i < nodeCount; i++) {
            double t = (double) i / (nodeCount - 1);

            double backwardAmount = calculateBackwardOffset(t);

            double forwardProgress = calculateForwardProgress(t);

            double curlAmount = Math.sin(t * Math.PI) * lateralCurl * totalDistance;

            Vec3 basePos = start.add(direction.scale(forwardProgress));
            Vec3 backOffset = forwardDir.scale(-backwardAmount * totalDistance * chargeBackDistance);
            Vec3 curlOffset = curlDirection.scale(curlAmount);

            double jitterScale = Math.sin(t * Math.PI) * 0.02;
            Vec3 jitter = new Vec3(
                    random.nextGaussian() * jitterScale,
                    Math.abs(random.nextGaussian()) * jitterScale,
                    random.nextGaussian() * jitterScale
            );

            controlPoints.add(basePos.add(backOffset).add(curlOffset).add(jitter));
        }

        return controlPoints;
    }

    private double calculateBackwardOffset(double t) {
        if (t <= CHARGE_BACK_POSITION) {
            double phase = t / CHARGE_BACK_POSITION;
            return smoothStep(phase);
        } else if (t <= STRIKE_ACCELERATION) {
            double phase = (t - CHARGE_BACK_POSITION) / (STRIKE_ACCELERATION - CHARGE_BACK_POSITION);
            return smoothStep(1.0 - phase);
        } else {
            return 0.0;
        }
    }

    private double calculateForwardProgress(double t) {
        if (t <= STRIKE_ACCELERATION) {
            return t / STRIKE_ACCELERATION * 0.3;
        } else {
            double strikePhase = (t - STRIKE_ACCELERATION) / (1.0 - STRIKE_ACCELERATION);
            double accelerated = Math.pow(strikePhase, 1.5);
            return 0.3 + accelerated * 0.7;
        }
    }

    private double smoothStep(double t) {
        return t * t * (3.0 - 2.0 * t);
    }
}
