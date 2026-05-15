package ru.nsu.fit.g23210.lunkova.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class EditorPanel extends JPanel {
    private static final double MIN_SCALE = 20.0;
    private static final double MAX_SCALE = 800.0;
    private static final double ZOOM_IN_FACTOR = 1.1;
    private static final double ZOOM_OUT_FACTOR = 1.0 / ZOOM_IN_FACTOR;
    private static final int FIT_PADDING = 40;

    private final List<Point2D.Double> controlPoints = new ArrayList<>();
    private int draggedIndex = -1;
    private boolean panning = false;
    private Point lastMousePoint;

    // N - число отрезков на один участок B-сплайна
    private int segmentsPerSpline = 30;

    // Масштаб: сколько пикселей соответствует 1 единице мировых координат
    private double scale = 100.0;

    // Координаты центра мирового пространства на экране
    private double originX;
    private double originY;

    private Runnable onControlPointsChanged;

    public EditorPanel() {
        setPreferredSize(new Dimension(600, 400));
        setBackground(new Color(30, 30, 30));

        resetToDefault();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (originX == 0.0 && originY == 0.0) {
                    resetView();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePoint = e.getPoint();

                if (SwingUtilities.isLeftMouseButton(e)) {
                    draggedIndex = findPoint(e.getPoint());
                } else if (SwingUtilities.isMiddleMouseButton(e)) {
                    panning = true;
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    int idx = findPoint(e.getPoint());
                    if (idx >= 0) {
                        controlPoints.remove(idx);
                        notifyControlPointsChanged();
                        repaint();
                    } else {
                        addPointAt(e.getPoint());
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedIndex = -1;
                panning = false;
                lastMousePoint = null;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedIndex >= 0) {
                    controlPoints.set(draggedIndex, toWorld(e.getPoint()));
                    notifyControlPointsChanged();
                    repaint();
                } else if (panning && lastMousePoint != null) {
                    int dx = e.getX() - lastMousePoint.x;
                    int dy = e.getY() - lastMousePoint.y;
                    originX += dx;
                    originY += dy;
                    repaint();
                }

                lastMousePoint = e.getPoint();
            }
        });

        addMouseWheelListener(e -> {
            double factor = e.getWheelRotation() < 0 ? ZOOM_IN_FACTOR : ZOOM_OUT_FACTOR;
            zoomAt(e.getPoint(), factor);
        });
    }

    public void setSegmentsPerSpline(int segmentsPerSpline) {
        this.segmentsPerSpline = Math.max(1, segmentsPerSpline);
        repaint();
    }

    public int getControlPointCount() {
        return controlPoints.size();
    }

    private double getOriginX() {
        return originX == 0.0 ? getWidth() / 2.0 : originX;
    }

    private double getOriginY() {
        return originY == 0.0 ? getHeight() / 2.0 : originY;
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

    private void addPointAt(Point screenPoint) {
        controlPoints.add(toWorld(screenPoint));
        notifyControlPointsChanged();
        repaint();
    }

    public void resetView() {
        originX = getWidth() / 2.0;
        originY = getHeight() / 2.0;
        scale = 100.0;
        repaint();
    }

    public void normalizeView() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        if (controlPoints.isEmpty()) {
            resetView();
            return;
        }

        double minU = Double.POSITIVE_INFINITY;
        double maxU = Double.NEGATIVE_INFINITY;
        double minV = Double.POSITIVE_INFINITY;
        double maxV = Double.NEGATIVE_INFINITY;

        for (Point2D.Double p : controlPoints) {
            minU = Math.min(minU, p.x);
            maxU = Math.max(maxU, p.x);
            minV = Math.min(minV, p.y);
            maxV = Math.max(maxV, p.y);
        }

        double widthWorld = Math.max(maxU - minU, 1e-6);
        double heightWorld = Math.max(maxV - minV, 1e-6);

        double availableWidth = Math.max(50.0, getWidth() - 2.0 * FIT_PADDING);
        double availableHeight = Math.max(50.0, getHeight() - 2.0 * FIT_PADDING);

        scale = clamp(Math.min(availableWidth / widthWorld, availableHeight / heightWorld), MIN_SCALE, MAX_SCALE);

        double centerU = (minU + maxU) / 2.0;
        double centerV = (minV + maxV) / 2.0;

        originX = getWidth() / 2.0 - centerU * scale;
        originY = getHeight() / 2.0 + centerV * scale;
        repaint();
    }

    private void zoomAt(Point anchor, double factor) {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        Point2D.Double before = toWorld(anchor);
        scale = clamp(scale * factor, MIN_SCALE, MAX_SCALE);
        originX = anchor.x - before.x * scale;
        originY = anchor.y + before.y * scale;
        repaint();
    }

    public void zoomIn() {
        zoomAt(new Point(getWidth() / 2, getHeight() / 2), ZOOM_IN_FACTOR);
    }

    public void zoomOut() {
        zoomAt(new Point(getWidth() / 2, getHeight() / 2), ZOOM_OUT_FACTOR);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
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

    private void drawGrid(Graphics2D g2) {
        g2.setColor(new Color(55, 55, 55));

        double stepWorld = chooseGridStep();
        double stepPixels = stepWorld * scale;

        if (stepPixels < 8.0) {
            return;
        }

        double startX = getOriginX() % stepPixels;
        if (startX < 0) {
            startX += stepPixels;
        }
        for (double x = startX; x <= getWidth(); x += stepPixels) {
            g2.drawLine((int) Math.round(x), 0, (int) Math.round(x), getHeight());
        }

        double startY = getOriginY() % stepPixels;
        if (startY < 0) {
            startY += stepPixels;
        }
        for (double y = startY; y <= getHeight(); y += stepPixels) {
            g2.drawLine(0, (int) Math.round(y), getWidth(), (int) Math.round(y));
        }
    }

    private double chooseGridStep() {
        double[] candidates = {0.1, 0.2, 0.5, 1.0, 2.0, 5.0, 10.0};
        for (double candidate : candidates) {
            if (candidate * scale >= 30.0) {
                return candidate;
            }
        }
        return 10.0;
    }

    private void drawAxes(Graphics2D g2) {
        int originX = (int) Math.round(getOriginX());
        int originY = (int) Math.round(getOriginY());

        g2.setColor(Color.GRAY);

        // Ось U
        g2.drawLine(0, originY, getWidth(), originY);
        g2.drawString("U", Math.max(5, getWidth() - 18), originY - 8);

        // Ось V
        g2.drawLine(originX, 0, originX, getHeight());
        g2.drawString("V", originX + 8, 18);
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
            g2.setColor(new Color(120, 40, 200));
            g2.drawOval(sp.x - 7, sp.y - 7, 14, 14);
            g2.setColor(Color.YELLOW);
        }
    }

    private void drawHelp(Graphics2D g2) {
        g2.setColor(new Color(220, 220, 220));
        g2.drawString("ЛКМ — двигать точку", 10, 18);
        g2.drawString("ПКМ по точке — удалить, ПКМ по пустому месту — добавить", 10, 34);
        g2.drawString("Средняя кнопка — двигать вид, колесо — масштаб", 10, 50);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (originX == 0.0 && originY == 0.0) {
            originX = getWidth() / 2.0;
            originY = getHeight() / 2.0;
        }

        drawGrid(g2);
        drawAxes(g2);
        drawControlPolygon(g2);
        drawSpline(g2);
        drawControlPoints(g2);
        drawHelp(g2);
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
        SwingUtilities.invokeLater(this::normalizeView);
        repaint();
    }

    public List<Point2D.Double> getSplinePoints() {
        return ru.nsu.fit.g23210.lunkova.model.builder.BSplineCalculator
                .buildSplinePoints(controlPoints, segmentsPerSpline);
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
        SwingUtilities.invokeLater(this::normalizeView);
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
