package net.plat12.essenceofminecraft.util.helpers;

import java.util.ArrayList;
import java.util.List;

public class StableInterpolation {
    private final double[] weights;
    private final List<Point> points;
    private double avgDistance;

    public StableInterpolation(List<Point> points) {
        this.points = new ArrayList<>(points);

        avgDistance = 0;
        for (int i = 0; i < points.size() - 1; i++) {
            avgDistance += Math.abs(points.get(i + 1).x - points.get(i).x);
        }
        avgDistance /= (points.size() - 1);

        int n = points.size();
        double[][] A = new double[n][n];
        double[] b = new double[n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                A[i][j] = radialBasisFunction(points.get(i).x, points.get(j).x);
            }
            b[i] = points.get(i).y;
        }

        weights = solveLinearSystem(A, b);
    }

    public static double interpolate(List<Point> points, double z) {
        StableInterpolation interpolator = new StableInterpolation(points);
        return interpolator.evaluate(z);
    }

    public double evaluate(double z) {
        double result = 0;
        for (int i = 0; i < points.size(); i++) {
            result += weights[i] * radialBasisFunction(z, points.get(i).x);
        }
        return result;
    }

    private double radialBasisFunction(double x1, double x2) {
        double r = Math.abs(x1 - x2) / avgDistance;
        return 1.0 / Math.sqrt(1 + r * r);
    }

    private double[] solveLinearSystem(double[][] A, double[] b) {
        int n = b.length;
        double[][] augmented = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, augmented[i], 0, n);
            augmented[i][n] = b[i];
        }
        for (int i = 0; i < n; i++) {
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(augmented[k][i]) > Math.abs(augmented[maxRow][i])) {
                    maxRow = k;
                }
            }
            double[] temp = augmented[i];
            augmented[i] = augmented[maxRow];
            augmented[maxRow] = temp;

            for (int k = i + 1; k < n; k++) {
                double c = -augmented[k][i] / augmented[i][i];
                for (int j = i; j <= n; j++) {
                    if (i == j) {
                        augmented[k][j] = 0;
                    } else {
                        augmented[k][j] += c * augmented[i][j];
                    }
                }
            }
        }
        double[] solution = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = 0.0;
            for (int j = i + 1; j < n; j++) {
                sum += augmented[i][j] * solution[j];
            }
            solution[i] = (augmented[i][n] - sum) / augmented[i][i];
        }
        return solution;
    }

    public record Point(double x, double y) {
    }

}
