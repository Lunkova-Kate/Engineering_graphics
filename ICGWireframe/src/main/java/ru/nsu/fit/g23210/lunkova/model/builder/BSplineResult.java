package ru.nsu.fit.g23210.lunkova.model.builder;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import static ru.nsu.fit.g23210.lunkova.model.builder.BSplineCalculator.splinePoint;

public class BSplineResult {
    public final List<Point2D.Double> splinePoints;
    public final List<Integer> sectionBoundaryIndices;

    public BSplineResult(List<Point2D.Double> splinePoints, List<Integer> sectionBoundaryIndices) {
        this.splinePoints = splinePoints;
        this.sectionBoundaryIndices = sectionBoundaryIndices;
    }

    public static BSplineResult buildSpline(List<Point2D.Double> controlPoints, int segmentsPerSpline) {
        List<Point2D.Double> splinePoints = new ArrayList<>();
        List<Integer> boundaryIndices = new ArrayList<>();

        if (controlPoints == null || controlPoints.size() < 4 || segmentsPerSpline < 1) {
            return new BSplineResult(splinePoints, boundaryIndices);
        }

        boundaryIndices.add(0); // начало всей кривой

        for (int i = 1; i < controlPoints.size() - 2; i++) {
            Point2D.Double p0 = controlPoints.get(i - 1);
            Point2D.Double p1 = controlPoints.get(i);
            Point2D.Double p2 = controlPoints.get(i + 1);
            Point2D.Double p3 = controlPoints.get(i + 2);

            int startJ = (i == 1) ? 0 : 1;

            for (int j = startJ; j <= segmentsPerSpline; j++) {
                double t = j / (double) segmentsPerSpline;
                splinePoints.add(splinePoint(t, p0, p1, p2, p3));
            }

            boundaryIndices.add(splinePoints.size() - 1); // конец очередного участка
        }

        return new BSplineResult(splinePoints, boundaryIndices);
    }

}