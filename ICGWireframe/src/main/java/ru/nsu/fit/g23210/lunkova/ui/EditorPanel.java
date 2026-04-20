package ru.nsu.fit.g23210.lunkova.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class EditorPanel extends JPanel {
    private final List<Point2D.Double> controlPoints = new ArrayList<>();
    private int draggedIndex = -1;

    // N - число отрезков на один участок B-сплайна
    private int segmentsPerSpline = 30;

    // Масштаб: сколько пикселей соответствует 1 единице мировых координат
    private double scale = 100.0;

    private Runnable onControlPointsChanged;


    public EditorPanel() {
        setPreferredSize(new Dimension(600, 400));
        setBackground(new Color(30, 30, 30));

        resetToDefault();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    draggedIndex = findPoint(e.getPoint());
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    int idx = findPoint(e.getPoint());
                    if (idx >= 0) {
                        controlPoints.remove(idx);
                        notifyControlPointsChanged();
                        repaint();
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedIndex = -1;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedIndex >= 0) {
                    controlPoints.set(draggedIndex, toWorld(e.getPoint()));
                    repaint();
                }
            }
        });
    }

    public void setSegmentsPerSpline(int segmentsPerSpline) {
        this.segmentsPerSpline = Math.max(1, segmentsPerSpline);
        repaint();
    }

    public int getControlPointCount() {
        return controlPoints.size();
    }

    private int getOriginX() {
        return getWidth() / 2;
    }

    private int getOriginY() {
        return getHeight() / 2;
    }

    // Перевод из мировых координат (u, v) в экранные пиксели
    private Point toScreen(Point2D.Double p) {
        int x = (int) Math.round(getOriginX() + p.x * scale);
        int y = (int) Math.round(getOriginY() - p.y * scale);
        return new Point(x, y);
    }

    // Перевод из экранных пикселей в мировые координаты (u, v)
    private Point2D.Double toWorld(Point p) {
        double u = (p.x - getOriginX()) / scale;
        double v = (getOriginY() - p.y) / scale;
        return new Point2D.Double(u, v);
    }

    private int findPoint(Point mousePoint) {
        for (int i = 0; i < controlPoints.size(); i++) {
            Point screenPoint = toScreen(controlPoints.get(i));
            if (screenPoint.distance(mousePoint) < 10) {
                return i;
            }
        }
        return -1;
    }

    // Вычисление одной точки B-сплайна по 4 опорным точкам
    // Это развернутая форма формулы r(t) = T * Ms * G
    private Point2D.Double splinePoint(double t,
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

    private void drawAxes(Graphics2D g2) {
        int originX = getOriginX();
        int originY = getOriginY();

        g2.setColor(Color.GRAY);

        // Ось U
        g2.drawLine(20, originY, getWidth() - 20, originY);
        g2.drawString("U", getWidth() - 25, originY - 8);

        // Ось V
        g2.drawLine(originX, 20, originX, getHeight() - 20);
        g2.drawString("V", originX + 8, 30);
    }

    private void drawControlPolygon(Graphics2D g2) {
        if (controlPoints.size() < 2) {
            return;
        }

        g2.setColor(Color.CYAN);
        for (int i = 0; i < controlPoints.size() - 1; i++) {
            Point p1 = toScreen(controlPoints.get(i));
            Point p2 = toScreen(controlPoints.get(i + 1));
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    private void drawSpline(Graphics2D g2) {
        if (controlPoints.size() < 4) {
            return;
        }

        g2.setColor(Color.GREEN);

        // Каждый участок строится по 4 соседним точкам:
        // P(i-1), P(i), P(i+1), P(i+2)
        for (int i = 1; i < controlPoints.size() - 2; i++) {
            Point2D.Double p0 = controlPoints.get(i - 1);
            Point2D.Double p1 = controlPoints.get(i);
            Point2D.Double p2 = controlPoints.get(i + 1);
            Point2D.Double p3 = controlPoints.get(i + 2);

            Point2D.Double prev = null;

            for (int j = 0; j <= segmentsPerSpline; j++) {
                double t = j / (double) segmentsPerSpline;
                Point2D.Double curr = splinePoint(t, p0, p1, p2, p3);

                if (prev != null) {
                    Point sPrev = toScreen(prev);
                    Point sCurr = toScreen(curr);
                    g2.drawLine(sPrev.x, sPrev.y, sCurr.x, sCurr.y);
                }

                prev = curr;
            }
        }
    }

    private void drawControlPoints(Graphics2D g2) {
        g2.setColor(Color.YELLOW);
        for (Point2D.Double p : controlPoints) {
            Point sp = toScreen(p);
            g2.fillOval(sp.x - 5, sp.y - 5, 10, 10);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawAxes(g2);
        drawControlPolygon(g2);
        drawSpline(g2);
        drawControlPoints(g2);
    }

    public void addPoint() {
        if (controlPoints.isEmpty()) {
            controlPoints.add(new Point2D.Double(0.0, 0.0));
        } else {
            Point2D.Double last = controlPoints.get(controlPoints.size() - 1);
            controlPoints.add(new Point2D.Double(last.x + 0.8, last.y));
        }
        notifyControlPointsChanged();
        repaint();
    }

    public void resetToDefault() {
        controlPoints.clear();

        controlPoints.add(new Point2D.Double(-2.0, 0.0));
        controlPoints.add(new Point2D.Double(-1.0, 1.0));
        controlPoints.add(new Point2D.Double(0.0, 0.5));
        controlPoints.add(new Point2D.Double(1.0, 1.5));
        controlPoints.add(new Point2D.Double(2.0, 0.3));

        notifyControlPointsChanged();
        repaint();
    }

    public List<Point2D.Double> getSplinePoints() {
        List<Point2D.Double> splinePoints = new ArrayList<>();

        if (controlPoints.size() < 4) {
            return splinePoints;
        }

        for (int i = 1; i < controlPoints.size() - 2; i++) {
            Point2D.Double p0 = controlPoints.get(i - 1);
            Point2D.Double p1 = controlPoints.get(i);
            Point2D.Double p2 = controlPoints.get(i + 1);
            Point2D.Double p3 = controlPoints.get(i + 2);

            int startJ = (i == 1) ? 0 : 1; //не дублировать общую точку стыка

            for (int j = startJ; j <= segmentsPerSpline; j++) {
                double t = j / (double) segmentsPerSpline;
                splinePoints.add(splinePoint(t, p0, p1, p2, p3));
            }
        }

        return splinePoints; //N * (K - 3) + 1
    }

    public List<Point2D.Double> getControlPoints() {
        List<Point2D.Double> copy = new ArrayList<>();
        for (Point2D.Double p : controlPoints) {
            copy.add(new Point2D.Double(p.x, p.y));
        }
        return copy;
    }

    public void setControlPoints(List<Point2D.Double> points) {
        controlPoints.clear();

        if (points != null) {
            for (Point2D.Double p : points) {
                controlPoints.add(new Point2D.Double(p.x, p.y));
            }
        }

        notifyControlPointsChanged();
        repaint();
    }

    public void setOnControlPointsChanged(Runnable onControlPointsChanged) {
        this.onControlPointsChanged = onControlPointsChanged;
    }
    private void notifyControlPointsChanged() {
        if (onControlPointsChanged != null) {
            onControlPointsChanged.run();
        }
    }
}