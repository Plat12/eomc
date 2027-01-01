package net.plat12.essenceofminecraft.util.spline;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public interface SplineGenerator {


    static double getPathLength(List<Vec3> path) {
        double length = 0;
        for (int i = 1; i < path.size(); i++) {
            length += path.get(i - 1).distanceTo(path.get(i));
        }
        return length;
    }

    default List<Vec3> generatePath(Vec3 start, Vec3 end, Random random) {
        int nodeCount = Math.clamp((long) Math.ceil(start.distanceTo(end) * 4), 16, 512);
        return this.generatePathNodes(start, end, nodeCount, random);
    }

    List<Vec3> generatePathNodes(Vec3 start, Vec3 end, int nodeCount, Random random);

    default List<Vec3> withNaturalOffset(List<Vec3> path, int seed) {
        List<Vec3> result = new ArrayList<>(path.size());
        for (int i = 0; i < path.size(); i++) {
            result.add(addNaturalOffset(path.get(i), (double) i / (path.size() - 1), seed));
        }
        return result;
    }


    default Vec3 interpolateSpline(List<Vec3> controlPoints, double t) {
        if (controlPoints.size() < 2) {
            throw new IllegalArgumentException("Need at least 2 control points");
        }

        if (controlPoints.size() == 2) {
            return lerp(controlPoints.get(0), controlPoints.get(1), t);
        }

        t = Math.max(0.0, Math.min(1.0, t));

        int segments = controlPoints.size() - 1;
        double segmentT = t * segments;
        int segmentIndex = (int) Math.floor(segmentT);

        if (segmentIndex >= segments) {
            segmentIndex = segments - 1;
            segmentT = segments;
        }

        double localT = segmentT - segmentIndex;

        Vec3 p0 = getControlPoint(controlPoints, segmentIndex - 1);
        Vec3 p1 = getControlPoint(controlPoints, segmentIndex);
        Vec3 p2 = getControlPoint(controlPoints, segmentIndex + 1);
        Vec3 p3 = getControlPoint(controlPoints, segmentIndex + 2);

        return catmullRom(p0, p1, p2, p3, localT);
    }


    default Vec3 getControlPoint(List<Vec3> points, int index) {
        if (index < 0) {
            Vec3 p1 = points.get(0);
            Vec3 p2 = points.get(1);
            return p1.add(p1.subtract(p2));
        } else if (index >= points.size()) {
            int lastIndex = points.size() - 1;
            Vec3 pn = points.get(lastIndex);
            Vec3 pn1 = points.get(lastIndex - 1);
            return pn.add(pn.subtract(pn1));
        } else {
            return points.get(index);
        }
    }

    default Vec3 catmullRom(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;

        double b0 = -0.5 * t3 + t2 - 0.5 * t;
        double b1 = 1.5 * t3 - 2.5 * t2 + 1.0;
        double b2 = -1.5 * t3 + 2.0 * t2 + 0.5 * t;
        double b3 = 0.5 * t3 - 0.5 * t2;

        return p0.scale(b0)
                .add(p1.scale(b1))
                .add(p2.scale(b2))
                .add(p3.scale(b3));
    }

    default Vec3 lerp(Vec3 a, Vec3 b, double t) {
        return a.scale(1.0 - t).add(b.scale(t));
    }

    default Vec3 addNaturalOffset(Vec3 basePosition, double t, int seed) {
        double offsetScale = 0.3 * Math.min(1.0, Math.min(t, 1.0 - t) / 0.15);
        double frequency = 3.0;

        double noiseX = smoothNoise(t * frequency, seed + 12345) * offsetScale;
        double noiseY = smoothNoise(t * frequency, seed + 67890) * offsetScale;
        double noiseZ = smoothNoise(t * frequency, seed + 54321) * offsetScale;

        noiseX += smoothNoise(t * frequency * 2.5, seed + 11111) * offsetScale * 0.3;
        noiseY += smoothNoise(t * frequency * 2.5, seed + 22222) * offsetScale * 0.3;
        noiseZ += smoothNoise(t * frequency * 2.5, seed + 33333) * offsetScale * 0.3;

        return basePosition.add(new Vec3(noiseX, noiseY, noiseZ));
    }

    default double smoothNoise(double x, int seed) {
        int intX = (int) Math.floor(x);
        double fracX = x - intX;

        double a = pseudoRandom(intX, seed);
        double b = pseudoRandom(intX + 1, seed);

        return cosineInterpolate(a, b, fracX);
    }

    default double pseudoRandom(int x, int seed) {
        int hash = x * 15731 + seed * 789221 + 1376312589;
        hash = (hash << 13) ^ hash;
        hash = hash * (hash * hash * 15731 + 789221) + 1376312589;

        return (1.0 - ((hash & 0x7fffffff) / 1073741824.0)) * 0.5;
    }

    default double cosineInterpolate(double a, double b, double t) {
        double ft = t * Math.PI;
        double f = (1.0 - Math.cos(ft)) * 0.5;
        return a * (1.0 - f) + b * f;
    }

}
