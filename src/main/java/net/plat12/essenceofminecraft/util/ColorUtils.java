package net.plat12.essenceofminecraft.util;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import java.util.*;

import static java.lang.Math.clamp;

public class ColorUtils {

    public static final List<ColorEntry> DYE_COLORS = List.of(
            new ColorEntry("White", 0xFFFFFF),
            new ColorEntry("Light Gray", 0xD9D9D9),
            new ColorEntry("Gray", 0x848484),
            new ColorEntry("Black", 0x27263D),
            new ColorEntry("Brown", 0x794621),
            new ColorEntry("Red", 0xD2443F),
            new ColorEntry("Orange", 0xE69E34),
            new ColorEntry("Yellow", 0xE7E72A),
            new ColorEntry("Lime", 0x83D41C),
            new ColorEntry("Green", 0x63862E),
            new ColorEntry("Cyan", 0x3C8EB0),
            new ColorEntry("Light Blue", 0x8FB9F4),
            new ColorEntry("Blue", 0x14499A),
            new ColorEntry("Purple", 0x8C39BC),
            new ColorEntry("Magenta", 0xE594DF),
            new ColorEntry("Pink", 0xF7B4D6)
    );

    public static int getAverageOklabColor(int[] pixels) {
        int totalPixels = pixels.length;
        if (totalPixels == 0) return 0x00FFFFFF;

        LabPixel[] labPixels = new LabPixel[totalPixels];
        int validPixelCount = 0;

        for (int pixel : pixels) {
            int alpha = (pixel >>> 24) & 0xFF;
            if (alpha == 0) continue;

            int red = (pixel >> 16) & 0xFF;
            int green = (pixel >> 8) & 0xFF;
            int blue = pixel & 0xFF;

            double rLinear = srgbToLinear(red / 255.0);
            double gLinear = srgbToLinear(green / 255.0);
            double bLinear = srgbToLinear(blue / 255.0);

            double[] lab = linearRgbToOkLab(rLinear, gLinear, bLinear);

            labPixels[validPixelCount++] = new LabPixel(lab[0], lab[1], lab[2], alpha / 255.0);
        }

        if (validPixelCount == 0) return 0x00FFFFFF;

        LabPixel[] validLabPixels = validPixelCount < totalPixels ?
                Arrays.copyOf(labPixels, validPixelCount) :
                labPixels;

        Cluster dominantCluster;

        List<Cluster> clusters = meanShiftClustering(validLabPixels);
        dominantCluster = Collections.max(clusters, Comparator.comparingDouble(c -> c.totalWeight));

        double sumAlpha = 0;
        for (int i = 0; i < validPixelCount; i++) {
            sumAlpha += validLabPixels[i].weight;
        }
        int avgAlpha = ModUtils.intRound((sumAlpha / totalPixels) * 255.0);

        double[] rgbLinear = okLabToLinearRgb(dominantCluster.centerL, dominantCluster.centerA, dominantCluster.centerB);
        int r = linearToSrgb(rgbLinear[0]);
        int g = linearToSrgb(rgbLinear[1]);
        int b = linearToSrgb(rgbLinear[2]);

        return (avgAlpha << 24) | (r << 16) | (g << 8) | b;
    }

    public static int findClosestColorIndex(int targetColor) {
        float[] targetHSV = rgbToHSV(targetColor);
        float targetHue = targetHSV[0];
        float targetSat = targetHSV[1];
        float targetVal = targetHSV[2];

        int closestIndex = 0;
        float minDistance = Float.MAX_VALUE;

        for (int i = 0; i < DYE_COLORS.size(); i++) {
            ColorEntry entry = DYE_COLORS.get(i);
            float[] entryHSV = rgbToHSV(entry.rgb);
            float entryHue = entryHSV[0];
            float entrySat = entryHSV[1];
            float entryVal = entryHSV[2];

            float distance = calculateColorDistance(targetHue, targetSat, targetVal,
                    entryHue, entrySat, entryVal);

            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        return closestIndex;
    }

    private static float[] rgbToHSV(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        float rf = r / 255.0f;
        float gf = g / 255.0f;
        float bf = b / 255.0f;

        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;

        float hue = 0;
        if (delta != 0) {
            if (max == rf) {
                hue = ((gf - bf) / delta) % 6;
            } else if (max == gf) {
                hue = (bf - rf) / delta + 2;
            } else {
                hue = (rf - gf) / delta + 4;
            }
            hue *= 60;
            if (hue < 0) {
                hue += 360;
            }
        }

        float saturation = (max == 0) ? 0 : delta / max;

        return new float[]{hue, saturation, max};
    }

    private static float calculateColorDistance(float h1, float s1, float v1,
                                                float h2, float s2, float v2) {
        float satThreshold = 0.15f;

        if (s1 < satThreshold && s2 < satThreshold) {
            return Math.abs(v1 - v2) * 2.0f;
        } else if (s1 < satThreshold || s2 < satThreshold) {
            float hueDiff = getHueDifference(h1, h2) / 180.0f;
            float satDiff = Math.abs(s1 - s2);
            float valDiff = Math.abs(v1 - v2);
            return hueDiff * 1.5f + satDiff * 2.0f + valDiff;
        } else {
            float hueDiff = getHueDifference(h1, h2) / 180.0f;
            float satDiff = Math.abs(s1 - s2);
            float valDiff = Math.abs(v1 - v2);
            return hueDiff * 3.0f + satDiff * 0.5f + valDiff * 0.5f;
        }
    }

    private static float getHueDifference(float hue1, float hue2) {
        float diff = Math.abs(hue1 - hue2);
        return Math.min(diff, 360 - diff);
    }

    private static List<Cluster> meanShiftClustering(LabPixel[] points) {
        final double BANDWIDTH = 0.1;
        final double BANDWIDTH_SQ = BANDWIDTH * BANDWIDTH;
        final double CONVERGENCE_THRESHOLD_SQ = 0.001 * 0.001;
        final int MAX_ITERATIONS = 15;
        final double MERGE_THRESHOLD_SQ = BANDWIDTH * 1.5 * BANDWIDTH * 1.5;
        final int LOOKUP_SIZE = 1000;
        final double LOOKUP_SCALE = LOOKUP_SIZE / (9 * BANDWIDTH_SQ);

        int seedCount = Math.min(points.length, 500);

        List<Cluster> clusters = new ArrayList<>();
        boolean[] processed = new boolean[points.length];


        final double[] gaussianLookup = new double[LOOKUP_SIZE];
        for (int i = 0; i < LOOKUP_SIZE; i++) {
            double distSq = i / LOOKUP_SCALE;
            gaussianLookup[i] = Math.exp(-distSq / (2 * BANDWIDTH_SQ));
        }

        int step = points.length / seedCount;
        for (int seedIdx = 0; seedIdx < points.length; seedIdx += step) {
            if (processed[seedIdx]) continue;

            LabPixel seed = points[seedIdx];
            double centerL = seed.L;
            double centerA = seed.a;
            double centerB = seed.b;

            boolean converged = false;
            int iteration = 0;

            while (!converged && iteration < MAX_ITERATIONS) {
                double newCenterL = 0, newCenterA = 0, newCenterB = 0;
                double totalWeight = 0;

                for (LabPixel point : points) {
                    double distSq = point.squaredDistanceTo(centerL, centerA, centerB);

                    if (distSq < 9 * BANDWIDTH_SQ) {
                        int lookupIdx = (int) (distSq * LOOKUP_SCALE);
                        if (lookupIdx >= LOOKUP_SIZE) lookupIdx = LOOKUP_SIZE - 1;

                        double weightFactor = gaussianLookup[lookupIdx];
                        double weight = point.weight * weightFactor;

                        newCenterL += point.L * weight;
                        newCenterA += point.a * weight;
                        newCenterB += point.b * weight;
                        totalWeight += weight;
                    }
                }

                if (totalWeight > 0) {
                    newCenterL /= totalWeight;
                    newCenterA /= totalWeight;
                    newCenterB /= totalWeight;

                    double shiftSq = Math.pow(newCenterL - centerL, 2) +
                            Math.pow(newCenterA - centerA, 2) +
                            Math.pow(newCenterB - centerB, 2);
                    converged = shiftSq < CONVERGENCE_THRESHOLD_SQ;

                    centerL = newCenterL;
                    centerA = newCenterA;
                    centerB = newCenterB;
                } else {
                    converged = true;
                }

                iteration++;
            }

            boolean merged = false;
            for (Cluster existing : clusters) {
                double distSq = Math.pow(existing.centerL - centerL, 2) +
                        Math.pow(existing.centerA - centerA, 2) +
                        Math.pow(existing.centerB - centerB, 2);

                if (distSq < MERGE_THRESHOLD_SQ) {
                    merged = true;
                    break;
                }
            }

            if (!merged) {
                Cluster newCluster = new Cluster(centerL, centerA, centerB);

                for (int i = 0; i < points.length; i++) {
                    if (processed[i]) continue;

                    LabPixel point = points[i];
                    double distSq = point.squaredDistanceTo(centerL, centerA, centerB);

                    if (distSq < 4 * BANDWIDTH_SQ) {
                        newCluster.addPoint(point);
                        processed[i] = true;
                    }
                }

                newCluster.updateCenter();
                clusters.add(newCluster);
            }
        }

        boolean[] merged = new boolean[clusters.size()];
        List<Cluster> mergedClusters = new ArrayList<>();

        for (int i = 0; i < clusters.size(); i++) {
            if (merged[i]) continue;

            Cluster c = clusters.get(i);

            for (int j = i + 1; j < clusters.size(); j++) {
                if (merged[j]) continue;

                Cluster other = clusters.get(j);
                double distSq = Math.pow(c.centerL - other.centerL, 2) +
                        Math.pow(c.centerA - other.centerA, 2) +
                        Math.pow(c.centerB - other.centerB, 2);

                if (distSq < MERGE_THRESHOLD_SQ) {
                    for (int k = 0; k < other.pointCount; k++) {
                        c.addPoint(other.points[k]);
                    }
                    c.updateCenter();
                    merged[j] = true;
                }
            }

            mergedClusters.add(c);
        }

        return mergedClusters;
    }

    public static double srgbToLinear(double c) {
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int linearToSrgb(double linear) {
        double v = linear <= 0.0031308 ?
                linear * 12.92 :
                1.055 * Math.pow(linear, 1 / 2.4) - 0.055;
        return clamp(ModUtils.intRound(v * 255), 0, 255);
    }

    public static double[] linearRgbToOkLab(double r, double g, double b) {
        double l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b;
        double m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b;
        double s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b;

        double l_ = Math.cbrt(l);
        double m_ = Math.cbrt(m);
        double s_ = Math.cbrt(s);

        return new double[]{
                0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_,
                1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_,
                0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
        };
    }

    public static double[] okLabToLinearRgb(double L, double a, double b) {
        double l_ = L + 0.3963377774 * a + 0.2158037573 * b;
        double m_ = L - 0.1055613458 * a - 0.0638541728 * b;
        double s_ = L - 0.0894841775 * a - 1.2914855480 * b;

        double l = l_ * l_ * l_;
        double m = m_ * m_ * m_;
        double s = s_ * s_ * s_;

        return new double[]{
                Math.clamp(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s, 0, 1),
                Math.clamp(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s, 0, 1),
                Math.clamp(-0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s, 0, 1)
        };
    }


    public static int getVividAverageColor(int[] pixels) {
        double lightness = 0, greenRed = 0, blueYellow = 0, totalWeight = 0;
        for (int pixel : pixels) {
            double[] lab = linearRgbToOkLab(
                    srgbToLinear(ARGB.red(pixel) / 255.0),
                    srgbToLinear(ARGB.green(pixel) / 255.0),
                    srgbToLinear(ARGB.blue(pixel) / 255.0));
            double weight = 0.02 + Math.hypot(lab[1], lab[2]);
            lightness += lab[0] * weight;
            greenRed += lab[1] * weight;
            blueYellow += lab[2] * weight;
            totalWeight += weight;
        }
        double[] rgb = okLabToLinearRgb(lightness / totalWeight, greenRed / totalWeight, blueYellow / totalWeight);
        return ARGB.color(linearToSrgb(rgb[0]), linearToSrgb(rgb[1]), linearToSrgb(rgb[2]));
    }

    public static int averagePixels(int[] pixels) {
        double redSum = 0, greenSum = 0, blueSum = 0;
        int visiblePixels = 0;
        for (int pixel : pixels) {
            if (ARGB.alpha(pixel) == 0) continue;
            redSum += ARGB.srgbToLinearChannel(ARGB.red(pixel));
            greenSum += ARGB.srgbToLinearChannel(ARGB.green(pixel));
            blueSum += ARGB.srgbToLinearChannel(ARGB.blue(pixel));
            visiblePixels++;
        }
        return visiblePixels == 0 ? 0xFFFFFFFF : ARGB.color(
                ARGB.linearToSrgbChannel((float) (redSum / visiblePixels)),
                ARGB.linearToSrgbChannel((float) (greenSum / visiblePixels)),
                ARGB.linearToSrgbChannel((float) (blueSum / visiblePixels))
        );
    }

    public static int averageColors(List<Integer> colors) {
        if (colors == null || colors.isEmpty()) {
            return 0xFFFFFF;
        }

        if (colors.size() == 1) {
            return colors.getFirst();
        }


        double rSum = 0.0, gSum = 0.0, bSum = 0.0;
        int size = colors.size();

        for (int color : colors) {
            int r = (color >> 16) & 0xFF;
            int g = (color >> 8) & 0xFF;
            int b = color & 0xFF;

            double rLinear = Math.pow(r / 255.0, 2.2);
            double gLinear = Math.pow(g / 255.0, 2.2);
            double bLinear = Math.pow(b / 255.0, 2.2);

            rSum += rLinear;
            gSum += gLinear;
            bSum += bLinear;
        }

        double rAvgLinear = rSum / size;
        double gAvgLinear = gSum / size;
        double bAvgLinear = bSum / size;

        int r = ModUtils.intRound(Math.pow(rAvgLinear, 1 / 2.2) * 255);
        int g = ModUtils.intRound(Math.pow(gAvgLinear, 1 / 2.2) * 255);
        int b = ModUtils.intRound(Math.pow(bAvgLinear, 1 / 2.2) * 255);

        r = Math.max(0, Math.min(255, r));
        g = Math.max(0, Math.min(255, g));
        b = Math.max(0, Math.min(255, b));

        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    private static float[] rgbToHsl(int r, int g, int b) {
        float[] hsl = new float[3];

        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;

        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;

        hsl[2] = (max + min) / 2f;

        if (delta == 0) {
            hsl[0] = 0;
            hsl[1] = 0;
        } else {
            hsl[1] = hsl[2] > 0.5f ? delta / (2f - max - min) : delta / (max + min);

            if (max == rf) {
                hsl[0] = (gf - bf) / delta + (gf < bf ? 6 : 0);
            } else if (max == gf) {
                hsl[0] = (bf - rf) / delta + 2;
            } else {
                hsl[0] = (rf - gf) / delta + 4;
            }

            hsl[0] /= 6f;
        }

        return hsl;
    }

    public static int interpolateColors(int color1, int color2, float progress, Random random, float environmentalFactor) {
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        float melanophoreResponse = random.nextFloat() * 0.2f + 0.8f;
        float xanthophoreResponse = random.nextFloat() * 0.3f + 0.6f;
        float iridophoreResponse = random.nextFloat() * 0.4f + 0.3f;

        float neuralDelay = random.nextFloat() * 0.1f;
        float adjustedProgress = Math.max(0, progress - neuralDelay);


        float rLayerEffect = easeOutElastic(adjustedProgress * melanophoreResponse);
        float gLayerEffect = easeOutExpo(adjustedProgress * xanthophoreResponse);
        float bLayerEffect = easeInOutQuart(adjustedProgress * iridophoreResponse);

        float speedMultiplier = 1.0f;

        if (environmentalFactor < 0.5f) {
            speedMultiplier = 0.5f + ((environmentalFactor + 1.0f) / 3.0f);
        } else if (environmentalFactor > 0.5f) {
            speedMultiplier = 1.0f + ((environmentalFactor - 0.5f) / 3.0f);
        }

        rLayerEffect = clampZeroOne(Mth.lerp(progress * speedMultiplier, 0, rLayerEffect));
        gLayerEffect = clampZeroOne(Mth.lerp(progress * speedMultiplier, 0, gLayerEffect));
        bLayerEffect = clampZeroOne(Mth.lerp(progress * speedMultiplier, 0, bLayerEffect));

        int neuralUnits = 4 + random.nextInt(3);
        float[] neuralActivation = new float[neuralUnits];
        for (int i = 0; i < neuralUnits; i++) {
            neuralActivation[i] = (random.nextFloat() - 0.5f) * 0.2f;
        }

        rLayerEffect = clampZeroOne(rLayerEffect + neuralActivation[random.nextInt(neuralUnits)]);
        gLayerEffect = clampZeroOne(gLayerEffect + neuralActivation[random.nextInt(neuralUnits)]);
        bLayerEffect = clampZeroOne(bLayerEffect + neuralActivation[random.nextInt(neuralUnits)]);


        if (random.nextFloat() < 0.15f) {
            float viewingAngle = (float) Math.sin(progress * Math.PI * 3) * 0.2f;
            bLayerEffect = clampZeroOne(bLayerEffect + viewingAngle);
        }

        if (progress > 0.7f && random.nextFloat() < 0.2f) {
            float fatigueAmount = (progress - 0.7f) * 0.5f;
            rLayerEffect = Math.max(rLayerEffect - (fatigueAmount * random.nextFloat()), 0);
            gLayerEffect = Math.max(gLayerEffect - (fatigueAmount * random.nextFloat()), 0);
            bLayerEffect = Math.max(bLayerEffect - (fatigueAmount * random.nextFloat()), 0);
        }

        int r = (int) Mth.lerp(rLayerEffect, r1, r2);
        int g = (int) Mth.lerp(gLayerEffect, g1, g2);
        int b = (int) Mth.lerp(bLayerEffect, b1, b2);

        return (r << 16) | (g << 8) | b;
    }

    public static int getNegativeColor(int rgb) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;

        int negativeRed = 255 - red;
        int negativeGreen = 255 - green;
        int negativeBlue = 255 - blue;

        return (negativeRed << 16) | (negativeGreen << 8) | negativeBlue;
    }


    public static int saturate(int color, float amount) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        float[] hsl = rgbToHsl(r, g, b);

        hsl[1] = Math.max(0, Math.min(1, hsl[1] + amount));

        float h = hsl[0];
        float s = hsl[1];
        float l = hsl[2];

        float c = (1 - Math.abs(2 * l - 1)) * s;
        float x = c * (1 - Math.abs((h * 6) % 2 - 1));
        float m = l - c / 2;

        float rOut = 0, gOut = 0, bOut = 0;
        float h6 = h * 6;

        if (h6 < 1) {
            rOut = c;
            gOut = x;
            bOut = 0;
        } else if (h6 < 2) {
            rOut = x;
            gOut = c;
            bOut = 0;
        } else if (h6 < 3) {
            rOut = 0;
            gOut = c;
            bOut = x;
        } else if (h6 < 4) {
            rOut = 0;
            gOut = x;
            bOut = c;
        } else if (h6 < 5) {
            rOut = x;
            gOut = 0;
            bOut = c;
        } else {
            rOut = c;
            gOut = 0;
            bOut = x;
        }

        int rFinal = Math.round((rOut + m) * 255);
        int gFinal = Math.round((gOut + m) * 255);
        int bFinal = Math.round((bOut + m) * 255);

        return (rFinal << 16) | (gFinal << 8) | bFinal;
    }

    public static int tintColor(int baseColor, int tintColor) {
        int baseRed = (baseColor >> 16) & 0xFF;
        int baseGreen = (baseColor >> 8) & 0xFF;
        int baseBlue = baseColor & 0xFF;

        int tintRed = (tintColor >> 16) & 0xFF;
        int tintGreen = (tintColor >> 8) & 0xFF;
        int tintBlue = tintColor & 0xFF;

        int resultRed = (baseRed / 2) + (tintRed / 2);
        int resultGreen = (baseGreen / 2) + (tintGreen / 2);
        int resultBlue = (baseBlue / 2) + (tintBlue / 2);

        return (resultRed << 16) | (resultGreen << 8) | resultBlue;
    }


    public static int mixColorsSubtractive(int color1, int color2) {
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        double lr1 = srgbToLinear(r1 / 255.0);
        double lg1 = srgbToLinear(g1 / 255.0);
        double lb1 = srgbToLinear(b1 / 255.0);

        double lr2 = srgbToLinear(r2 / 255.0);
        double lg2 = srgbToLinear(g2 / 255.0);
        double lb2 = srgbToLinear(b2 / 255.0);

        int rM = linearToSrgb(1 - (1 - ((1 - (1 - lr1)) * (1 - (1 - lr2)))));
        int gM = linearToSrgb(1 - (1 - ((1 - (1 - lg1)) * (1 - (1 - lg2)))));
        int bM = linearToSrgb(1 - (1 - ((1 - (1 - lb1)) * (1 - (1 - lb2)))));

        return (rM << 16) | (gM << 8) | bM;
    }

    public static int mixColorsSubtractive(int... colors) {
        int length = colors.length;
        if (length == 0) {
            return 0;
        }
        int result = colors[0];
        if (length == 1) {
            return result;
        }
        for (int i = 1; i < length; i++) {
            result = mixColorsSubtractive(result, colors[i]);
        }
        return result;
    }

    public static int blendPaint(int existingColor, int colorToAdd, int blends) {
        if (blends < 2 || existingColor == colorToAdd) return existingColor;
        return PaintMixer.mix(existingColor, colorToAdd, 1.0D / blends);
    }


    private static float easeOutElastic(float t) {
        float p = 0.3f;
        return (float) Math.pow(2, -10 * t) * (float) Math.sin((t - p / 4) * (Math.TAU) / p) + 1;
    }

    private static float easeOutExpo(float t) {
        return t == 1 ? 1 : 1 - (float) Math.pow(2, -10 * t);
    }

    private static float easeInOutQuart(float t) {
        return t < 0.5 ? 8 * t * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 4) / 2;
    }


    private static float clampZeroOne(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }


    public record ColorEntry(String name, int rgb) {
    }

    private record LabPixel(double L, double a, double b, double weight) {

        double squaredDistanceTo(double otherL, double otherA, double otherB) {
            double dL = this.L - otherL;
            double da = this.a - otherA;
            double db = this.b - otherB;
            return dL * dL + da * da + db * db;
        }
    }

    private static class Cluster {
        double centerL, centerA, centerB;
        double totalWeight;
        LabPixel[] points;
        int pointCount;

        Cluster(double L, double a, double b) {
            this.centerL = L;
            this.centerA = a;
            this.centerB = b;
            this.totalWeight = 0;
            this.points = new LabPixel[16];
            this.pointCount = 0;
        }

        void addPoint(LabPixel point) {
            if (pointCount == points.length) {
                points = Arrays.copyOf(points, points.length * 2);
            }
            points[pointCount++] = point;
            totalWeight += point.weight;
        }

        void updateCenter() {
            if (pointCount == 0) return;

            double sumL = 0, sumA = 0, sumB = 0, sumWeight = 0;
            for (int i = 0; i < pointCount; i++) {
                LabPixel p = points[i];
                double w = p.weight;
                sumL += p.L * w;
                sumA += p.a * w;
                sumB += p.b * w;
                sumWeight += w;
            }

            if (sumWeight > 0) {
                centerL = sumL / sumWeight;
                centerA = sumA / sumWeight;
                centerB = sumB / sumWeight;
                totalWeight = sumWeight;
            }
        }
    }

}
