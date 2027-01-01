package net.plat12.essenceofminecraft.util.spline.generators;

import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;

public enum SplineGeneratorType implements AutoStringRepresentable {
    WISP(new WispSpline()),
    ARC(new ArcSpline());


    private final SplineGenerator splineGenerator;

    SplineGeneratorType(SplineGenerator splineGenerator) {
        this.splineGenerator = splineGenerator;
    }

    public SplineGenerator getSplineGenerator() {
        return splineGenerator;
    }
}
