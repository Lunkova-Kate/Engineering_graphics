package ru.nsu.fit.g23210.lunkova.Algorithms;

import java.awt.*;
import java.awt.image.BufferedImage;

public class StampShape {
    private int vertices;
    private boolean isStar;

    public StampShape(int vertices, boolean isStar) {
        this.vertices = vertices;
        this.isStar = isStar;
    }

    public void draw(BufferedImage image, int centerX, int centerY,
                     int radius, double rotationDegrees, Color color) {

        double rotationRad = Math.toRadians(rotationDegrees);

        if (isStar) {
            drawStarWithBresenhem(image, centerX, centerY, radius, rotationRad, color);
        } else {
            drawPolygonWithBresenhem(image, centerX, centerY, radius, rotationRad, color);
        }
    }

    private void drawPolygonWithBresenhem(BufferedImage image, int centerX, int centerY,
                                          int radius, double rotation, Color color) {
        int[] xPoints = new int[vertices];
        int[] yPoints = new int[vertices];

        for (int i = 0; i < vertices; i++) {
            double angle = rotation + 2 * Math.PI * i / vertices;
            xPoints[i] = centerX + (int) (radius * Math.cos(angle));
            yPoints[i] = centerY + (int) (radius * Math.sin(angle));
        }

        for (int i = 0; i < vertices; i++) {
            int next = (i + 1) % vertices; // замыкаем
            Bresenhem.drawLine(image, xPoints[i], yPoints[i],
                    xPoints[next], yPoints[next], color);

        }
    }

    private void drawStarWithBresenhem(BufferedImage image, int centerX, int centerY,
                                       int radius, double rotation, Color color) {
        int points = vertices * 2;
        int[] xPoints = new int[points];
        int[] yPoints = new int[points];

        double outerRadius = radius;
        double innerRadius = radius * 0.5;

        for (int i = 0; i < points; i++) {
            double angle = rotation +  Math.PI * i / vertices;
            double r = (i % 2 == 0) ? outerRadius : innerRadius;
            xPoints[i] = centerX + (int) (r * Math.cos(angle));
            yPoints[i] = centerY + (int) (r * Math.sin(angle));
        }


        for (int i = 0; i < points; i++) {
            int next = (i + 1) % points;
            Bresenhem.drawLine(image, xPoints[i], yPoints[i],
                    xPoints[next], yPoints[next], color);
        }
    }


}