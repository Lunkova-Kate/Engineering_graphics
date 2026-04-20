package ru.nsu.fit.g23210.lunkova.model.builder;


import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class BSplineCalculator {

    private BSplineCalculator() {
    }

    public static List<Point2D.Double> buildSplinePoints(List<Point2D.Double> controlPoints, int segmentsPerSpline) {
        List<Point2D.Double> splinePoints = new ArrayList<>();

        if (controlPoints == null || controlPoints.size() < 4 || segmentsPerSpline < 1) {
            return splinePoints;
        }

        for (int i = 1; i < controlPoints.size() - 2; i++) {
            Point2D.Double p0 = controlPoints.get(i - 1);
            Point2D.Double p1 = controlPoints.get(i);
            Point2D.Double p2 = controlPoints.get(i + 1);
            Point2D.Double p3 = controlPoints.get(i + 2);

            int startJ = (i == 1) ? 0 : 1; // не дублировать общую точку стыка

            for (int j = startJ; j <= segmentsPerSpline; j++) {
                double t = j / (double) segmentsPerSpline;
                splinePoints.add(splinePoint(t, p0, p1, p2, p3));
            }
        }

        return splinePoints;
    }

    static Point2D.Double splinePoint(double t,
                                      Point2D.Double p0,
                                      Point2D.Double p1,
                                      Point2D.Double p2,
                                      Point2D.Double p3) {
        double t2 = t * t;
        double t3 = t2 * t;

        double b0 = (-t3 + 3 * t2 - 3 * t + 1) / 6.0;
        double b1 = (3 * t3 - 6 * t2 + 4) / 6.0;
        double b2 = (-3 * t3 + 3 * t2 + 3 * t + 1) / 6.0;
        double b3 = t3 / 6.0;

        double u = p0.x * b0 + p1.x * b1 + p2.x * b2 + p3.x * b3;
        double v = p0.y * b0 + p1.y * b1 + p2.y * b2 + p3.y * b3;

        return new Point2D.Double(u, v);
    }
}
