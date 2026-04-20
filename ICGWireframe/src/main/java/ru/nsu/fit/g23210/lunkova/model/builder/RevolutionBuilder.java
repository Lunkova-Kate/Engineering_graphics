package ru.nsu.fit.g23210.lunkova.model.builder;

import ru.nsu.fit.g23210.lunkova.model.segment.Point3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class RevolutionBuilder {

    public static List<Segment3D> buildRevolution(List<Point2D.Double> splinePoints, int m, int n, int m1) {
        List<Segment3D> segments = new ArrayList<>();

        if (splinePoints == null || splinePoints.size() < 2 || m < 2 || n < 1 || m1 < 1) {
            return segments;
        }

        int pointCount = splinePoints.size();
        Point3D[][] surface = new Point3D[m][pointCount];

        // 1. Строим M образующих
        for (int j = 0; j < m; j++) {
            double phi = 2.0 * Math.PI * j / m;
            double cosPhi = Math.cos(phi);
            double sinPhi = Math.sin(phi);

            for (int i = 0; i < pointCount; i++) {
                Point2D.Double p = splinePoints.get(i);

                double u = p.x;
                double v = p.y;

                double x = v * cosPhi;
                double y = v * sinPhi;
                double z = u;

                surface[j][i] = new Point3D(x, y, z);
            }
        }

        // 2. Рисуем сами образующие
        for (int j = 0; j < m; j++) {
            for (int i = 0; i < pointCount - 1; i++) {
                segments.add(new Segment3D(surface[j][i], surface[j][i + 1]));
            }
        }

        // 3. Рисуем окружности только на концах участков B-сплайна
        // индексы: 0, n, 2n, ...
        for (int i = 0; i < pointCount; i += n) {
            Point2D.Double splinePoint = splinePoints.get(i);
            double u = splinePoint.x;
            double v = splinePoint.y;

            for (int j = 0; j < m; j++) {
                double phi1 = 2.0 * Math.PI * j / m;
                double phi2 = 2.0 * Math.PI * (j + 1) / m;

                Point3D prev = pointOnCircle(u, v, phi1);

                // если M1 = 1, будет один отрезок прямо до соседней образующей
                for (int k = 1; k <= m1; k++) {
                    double t = k / (double) m1;
                    double phi = phi1 + (phi2 - phi1) * t;

                    Point3D curr = pointOnCircle(u, v, phi);
                    segments.add(new Segment3D(prev, curr));
                    prev = curr;
                }
            }
        }

        return segments;
    }

    private static Point3D pointOnCircle(double u, double v, double phi) {
        double x = v * Math.cos(phi);
        double y = v * Math.sin(phi);
        double z = u;
        return new Point3D(x, y, z);
    }
}