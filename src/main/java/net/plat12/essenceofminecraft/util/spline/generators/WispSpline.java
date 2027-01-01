package net.plat12.essenceofminecraft.util.spline.generators;

import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class WispSpline implements SplineGenerator {

    private static final double MEANDER_AMPLITUDE = 4.0;
    private static final double MEANDER_FREQUENCY = 0.85;
    private static final double ALTITUDE_VARIANCE = 0.1;
    private static final double SEGMENT_LENGTH = 0.85;
    private static final double VARIANCE = 0.25;
    private double amplitude = MEANDER_AMPLITUDE;
    private double frequency = MEANDER_FREQUENCY;
    private double altitudeVariance = ALTITUDE_VARIANCE;
    private double segmentLength = SEGMENT_LENGTH;


    @Override
    public List<Vec3> generatePathNodes(Vec3 start, Vec3 end, int nodeCount, Random random) {
        if (nodeCount < 2) {
            return List.of(start, end);
        }
        amplitude = generateRandomParameter(MEANDER_AMPLITUDE, random);
        frequency = generateRandomParameter(MEANDER_FREQUENCY, random);
        altitudeVariance = generateRandomParameter(ALTITUDE_VARIANCE, random);
        segmentLength = generateRandomParameter(SEGMENT_LENGTH, random);


        List<Vec3> rawPath = generateMeanderingPath(start, end, random);

        List<Vec3> smoothPath = smoothPath(rawPath);

        return redistributePoints(smoothPath, nodeCount);
    }

    private double generateRandomParameter(double base, Random random) {
        return random.nextDouble(base - base * VARIANCE, base + base * VARIANCE);
    }

    private List<Vec3> generateMeanderingPath(Vec3 start, Vec3 end, Random pathRandom) {
        List<Vec3> controlPoints = new ArrayList<>();
        controlPoints.add(start);

        Vec3 direction = end.subtract(start);
        double totalDistance = direction.length();
        direction = direction.normalize();

        int intermediatePoints = Math.max(2, (int) (totalDistance / segmentLength));

        double rightPhaseOffset = pathRandom.nextDouble() * Math.PI * 2;
        double forwardPhaseOffset = pathRandom.nextDouble() * Math.PI * 2;

        for (int i = 1; i < intermediatePoints; i++) {
            double progress = (double) i / intermediatePoints;

            Vec3 basePos = start.add(direction.scale(totalDistance * progress));

            Vec3 meanderOffset = generateMeanderOffset(progress, direction, pathRandom, totalDistance, rightPhaseOffset, forwardPhaseOffset);

            double altitudeOffset = Math.sin(progress * Math.PI * frequency * 2) * altitudeVariance;
            altitudeOffset += (pathRandom.nextGaussian() * altitudeVariance * 0.3);

            double endDistance = Math.min(1.0, Math.min(progress, 1.0 - progress) / 0.3);
            double taperFactor = endDistance * endDistance * (3.0 - 2.0 * endDistance);
            Vec3 candidatePoint = basePos.add(meanderOffset.add(0, altitudeOffset, 0).scale(taperFactor));
            controlPoints.add(candidatePoint);
        }

        controlPoints.add(end);
        return controlPoints;
    }

    private Vec3 generateMeanderOffset(double progress, Vec3 mainDirection, Random random, double totalDistance, double rightPhaseOffset, double forwardPhaseOffset) {
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 right = mainDirection.cross(up);
        if (right.lengthSqr() < 0.01) {
            right = new Vec3(1, 0, 0);
        }
        right = right.normalize();

        Vec3 forward = right.cross(up).normalize();

        double phase1 = progress * Math.PI * frequency + rightPhaseOffset;
        double phase2 = progress * Math.PI * frequency * 1.7 + rightPhaseOffset + Math.PI * 0.3;
        double phase3 = progress * Math.PI * frequency * 0.6 + rightPhaseOffset + Math.PI * 0.8;

        double forwardPhase1 = progress * Math.PI * frequency + forwardPhaseOffset;
        double forwardPhase2 = progress * Math.PI * frequency * 1.7 + forwardPhaseOffset + Math.PI * 0.5;

        double rightOffset = Math.sin(phase1) * amplitude * 0.6 +
                Math.sin(phase2) * amplitude * 0.3 +
                Math.sin(phase3) * amplitude * 0.1;

        double forwardOffset = Math.sin(forwardPhase1) * amplitude * 0.4 +
                Math.sin(forwardPhase2) * amplitude * 0.2;

        rightOffset += random.nextGaussian() * amplitude * 0.1;
        forwardOffset += random.nextGaussian() * amplitude * 0.1;

        double scaleFactor = Math.min(1.0, totalDistance / 20.0);

        return right.scale(rightOffset * scaleFactor).add(forward.scale(forwardOffset * scaleFactor));
    }

    private List<Vec3> smoothPath(List<Vec3> controlPoints) {
        if (controlPoints.size() < 3) {
            return controlPoints;
        }

        List<Vec3> smoothed = new ArrayList<>();
        int segmentsPerSpan = 6;

        smoothed.add(controlPoints.get(0));

        for (int i = 0; i < controlPoints.size() - 1; i++) {
            Vec3 p0 = (i == 0) ? controlPoints.get(0) : controlPoints.get(i - 1);
            Vec3 p1 = controlPoints.get(i);
            Vec3 p2 = controlPoints.get(i + 1);
            Vec3 p3 = (i == controlPoints.size() - 2) ? controlPoints.get(i + 1) : controlPoints.get(i + 2);

            for (int s = 1; s <= segmentsPerSpan; s++) {
                double t = (double) s / segmentsPerSpan;
                Vec3 interpolated = catmullRom(p0, p1, p2, p3, t);
                smoothed.add(interpolated);
            }
        }

        return smoothed;
    }

    private List<Vec3> redistributePoints(List<Vec3> path, int targetCount) {
        List<Vec3> result = new ArrayList<>();
        result.add(path.get(0));

        if (targetCount > 2) {
            double totalLength = 0;
            List<Double> segmentLengths = new ArrayList<>();
            for (int i = 0; i < path.size() - 1; i++) {
                double segmentLength = path.get(i).distanceTo(path.get(i + 1));
                segmentLengths.add(segmentLength);
                totalLength += segmentLength;
            }

            double targetSpacing = totalLength / (targetCount - 1);
            double currentDistance = 0;
            int nextTargetIndex = 1;

            for (int i = 0; i < path.size() - 1 && nextTargetIndex < targetCount - 1; i++) {
                double segmentLength = segmentLengths.get(i);
                double segmentStart = currentDistance;
                double segmentEnd = currentDistance + segmentLength;

                while (nextTargetIndex < targetCount - 1) {
                    double targetDistance = nextTargetIndex * targetSpacing;

                    if (targetDistance >= segmentStart && targetDistance <= segmentEnd) {
                        double t = segmentLength > 0 ? (targetDistance - segmentStart) / segmentLength : 0;
                        Vec3 interpolated = lerp(path.get(i), path.get(i + 1), t);
                        result.add(interpolated);
                        nextTargetIndex++;
                    } else {
                        break;
                    }
                }

                currentDistance += segmentLength;
            }
        }

        result.add(path.getLast());
        return result;
    }

}