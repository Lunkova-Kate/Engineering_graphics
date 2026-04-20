package ru.nsu.fit.g23210.lunkova.model.builder;

import ru.nsu.fit.g23210.lunkova.model.segment.Point3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;

import java.util.ArrayList;
import java.util.List;

public class Normalizer {

    public static List<Segment3D> normalize(List<Segment3D> segments) {
        List<Segment3D> result = new ArrayList<>();

        if (segments == null || segments.isEmpty()) {
            return result;
        }

        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        // габаритный бокс
        for (Segment3D segment : segments) {
            Point3D[] points = {segment.p1, segment.p2};

            for (Point3D p : points) {
                minX = Math.min(minX, p.x);
                maxX = Math.max(maxX, p.x);

                minY = Math.min(minY, p.y);
                maxY = Math.max(maxY, p.y);

                minZ = Math.min(minZ, p.z);
                maxZ = Math.max(maxZ, p.z);
            }
        }

        //  Центр бокса
        double centerX = (minX + maxX) / 2.0;
        double centerY = (minY + maxY) / 2.0;
        double centerZ = (minZ + maxZ) / 2.0;

        // Размеры по осям
        double sizeX = maxX - minX;
        double sizeY = maxY - minY;
        double sizeZ = maxZ - minZ;

        double maxSize = Math.max(sizeX, Math.max(sizeY, sizeZ));

        if (maxSize < 1e-9) {
            return segments;
        }

        //  Масштабируем так, чтобы фигура влезла в [-1;1]
        double scale = 2.0 / maxSize;

        // Создаём новый список нормализованных сегментов
        for (Segment3D segment : segments) {
            Point3D np1 = normalizePoint(segment.p1, centerX, centerY, centerZ, scale);
            Point3D np2 = normalizePoint(segment.p2, centerX, centerY, centerZ, scale);

            result.add(new Segment3D(np1, np2));
        }

        return result;
    }

    private static Point3D normalizePoint(Point3D p,
                                          double centerX,
                                          double centerY,
                                          double centerZ,
                                          double scale) {
        double x = (p.x - centerX) * scale;
        double y = (p.y - centerY) * scale;
        double z = (p.z - centerZ) * scale;

        return new Point3D(x, y, z);
    }
}