package ru.nsu.fit.g23210.lunkova.ui;

import ru.nsu.fit.g23210.lunkova.model.builder.Matrix4;
import ru.nsu.fit.g23210.lunkova.model.segment.Point3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Point4D;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

public class RenderPanel extends JPanel {
    private boolean showAxes = true;
    private double rotationX = Math.toRadians(20);
    private double rotationY = Math.toRadians(30);
    private double rotationZ = 0;
    private int lastMouseX;
    private int lastMouseY;
    private boolean dragging = false;

    private double zn = 1.0;
    private double zf = 30.0;
    private double sw = 2.0;
    private double sh = 2.0;

    private static final double MIN_ZN = 0.2;
    private static final double MAX_ZN = 10.0;
    private static final double ZN_STEP = 0.1;

    private final Point3D pCam = new Point3D(-10.0, 0.0, 0.0);
    private final Point3D pView = new Point3D(10.0, 0.0, 0.0);
    private final Point3D vUp = new Point3D(0.0, 1.0, 0.0);






    private List<Segment3D> segments = new ArrayList<>();

    public RenderPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 600));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    dragging = true;
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    dragging = false;
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!dragging) {
                    return;
                }

                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                rotationY += dx * 0.01;
                rotationX += dy * 0.01;

                lastMouseX = e.getX();
                lastMouseY = e.getY();

                repaint();
            }
        });

        addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                int notches = e.getWheelRotation();

                if (notches < 0) {
                    // колесо вверх -> приближение
                    zn = Math.min(MAX_ZN, zn + ZN_STEP);
                } else if (notches > 0) {
                    // колесо вниз -> отдаление
                    zn = Math.max(MIN_ZN, zn - ZN_STEP);
                }

                repaint();
            }
        });
    }

    public void setShowAxes(boolean show) {
        this.showAxes = show;
        repaint();
    }

    public void resetRotation() {
        rotationX = Math.toRadians(20);
        rotationY = Math.toRadians(30);
        rotationZ = 0;
        repaint();
    }

    public void setSegments(List<Segment3D> segments) {
        this.segments = segments != null ? segments : new ArrayList<>();
        repaint();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawWireframe(g2);

        if (showAxes) {
            drawAxes3D(g2);
        }
    }
    private void drawWireframe(Graphics2D g2) {
        if (segments == null || segments.isEmpty()) {
            g2.setColor(Color.BLACK);
            g2.drawString("3D Wireframe", 50, 50);
            return;
        }

        double aspect = getWidth() / (double) getHeight();
        sh = sw / aspect;

        Matrix4 model = buildRotationMatrix();
        Matrix4 view = Matrix4.lookAt(pCam, pView, vUp);
        Matrix4 projection = Matrix4.perspectiveFrustum(zn, zf, sw, sh);

        Matrix4 worldToClip = projection.multiply(view).multiply(model);

        double minDepth = Double.POSITIVE_INFINITY;
        double maxDepth = Double.NEGATIVE_INFINITY;

        // 1. Сначала найдём диапазон глубин в текущем кадре
        for (Segment3D seg : segments) {
            Point3D rp1 = model.transform(seg.p1);
            Point3D rp2 = model.transform(seg.p2);

            double depth = segmentDepth(rp1, rp2);

            minDepth = Math.min(minDepth, depth);
            maxDepth = Math.max(maxDepth, depth);
        }

        // защита от деления на ноль
        if (maxDepth - minDepth < 1e-9) {
            maxDepth = minDepth + 1e-9;
        }

        // 2. Рисуем отрезки с цветом по глубине
        for (Segment3D seg : segments) {
            Point p1 = project(seg.p1, worldToClip, getWidth(), getHeight());
            Point p2 = project(seg.p2, worldToClip, getWidth(), getHeight());

            if (p1 != null && p2 != null) {
                Point3D rp1 = model.transform(seg.p1);
                Point3D rp2 = model.transform(seg.p2);

                g2.setColor(getDepthColor(rp1, rp2, minDepth, maxDepth));
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
    }


    private Matrix4 buildRotationMatrix() {
        Matrix4 rx = Matrix4.rotationX(rotationX);
        Matrix4 ry = Matrix4.rotationY(rotationY);
        Matrix4 rz = Matrix4.rotationZ(rotationZ);

        return rz.multiply(ry).multiply(rx);
    }
    private Matrix4 buildWorldToClipMatrix() {
        Matrix4 model = buildRotationMatrix();
        Matrix4 view = Matrix4.lookAt(pCam, pView, vUp);
        Matrix4 projection = Matrix4.perspectiveFrustum(zn, zf, sw, sh);

        return projection.multiply(view).multiply(model);
    }
    private Point project(Point3D p, Matrix4 worldToClip, int width, int height) {
        Point4D clip = worldToClip.transform(new Point4D(p.x, p.y, p.z, 1.0));

        if (Math.abs(clip.w) < 1e-9) {
            return null;
        }

        double ndcX = clip.x / clip.w;
        double ndcY = clip.y / clip.w;
        double ndcZ = clip.z / clip.w;

        // можно мягко отсекать совсем улетевшие точки
        if (ndcX < -10 || ndcX > 10 || ndcY < -10 || ndcY > 10 || ndcZ < -10 || ndcZ > 10) {
            return null;
        }

        int screenX = (int) Math.round((ndcX + 1.0) * 0.5 * width);
        int screenY = (int) Math.round((1.0 - ndcY) * 0.5 * height);

        return new Point(screenX, screenY);
    }

    private void drawAxes3D(Graphics2D g2) {
        int originX = 70;
        int originY = getHeight() - 70;
        double axisScale = 40.0;

        Matrix4 rotationMatrix = buildRotationMatrix();

        Point3D origin = rotationMatrix.transform(new Point3D(0.0, 0.0, 0.0));
        Point3D xAxis = rotationMatrix.transform(new Point3D(1.0, 0.0, 0.0));
        Point3D yAxis = rotationMatrix.transform(new Point3D(0.0, 1.0, 0.0));
        Point3D zAxis = rotationMatrix.transform(new Point3D(0.0, 0.0, 1.0));

        Point pOrigin = new Point(originX, originY);

        Point pX = new Point(
                (int) Math.round(originX + xAxis.x * axisScale),
                (int) Math.round(originY - xAxis.y * axisScale)
        );

        Point pY = new Point(
                (int) Math.round(originX + yAxis.x * axisScale),
                (int) Math.round(originY - yAxis.y * axisScale)
        );

        Point pZ = new Point(
                (int) Math.round(originX + zAxis.x * axisScale),
                (int) Math.round(originY - zAxis.y * axisScale)
        );

        g2.setColor(Color.RED);
        g2.drawLine(pOrigin.x, pOrigin.y, pX.x, pX.y);
        g2.drawString("X", pX.x + 4, pX.y);

        g2.setColor(Color.GREEN);
        g2.drawLine(pOrigin.x, pOrigin.y, pY.x, pY.y);
        g2.drawString("Y", pY.x + 4, pY.y);

        g2.setColor(Color.BLUE);
        g2.drawLine(pOrigin.x, pOrigin.y, pZ.x, pZ.y);
        g2.drawString("Z", pZ.x + 4, pZ.y);
    }
    private Color getDepthColor(Point3D p1, Point3D p2, Matrix4 worldToView) {
        Point3D v1 = worldToView.transform(p1);
        Point3D v2 = worldToView.transform(p2);

        double d1 = -v1.z;
        double d2 = -v2.z;
        double depth = (d1 + d2) / 2.0;

        double t = (depth - zn) / (zf - zn);
        t = Math.max(0.0, Math.min(1.0, t));

        int r = (int) Math.round(255 * (1.0 - t));
        int g = 0;
        int b = (int) Math.round(255 * t);

        return new Color(r, g, b);
    }

    public double getRotationX() {
        return rotationX;
    }

    public double getRotationY() {
        return rotationY;
    }

    public double getRotationZ() {
        return rotationZ;
    }

    public void setRotation(double rotationX, double rotationY, double rotationZ) {
        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;
        repaint();
    }

    public double getZn() {
        return zn;
    }

    public void setZn(double zn) {
        this.zn = zn;
        repaint();
    }

    private double segmentDepth(Point3D p1, Point3D p2) {
        double mx = (p1.x + p2.x) / 2.0;
        double my = (p1.y + p2.y) / 2.0;
        double mz = (p1.z + p2.z) / 2.0;

        double dx = mx - pCam.x;
        double dy = my - pCam.y;
        double dz = mz - pCam.z;

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private Color getDepthColor(Point3D p1, Point3D p2, double minDepth, double maxDepth) {
        double depth = segmentDepth(p1, p2);

        double t = (depth - minDepth) / (maxDepth - minDepth);
        t = Math.max(0.0, Math.min(1.0, t));

        // ближние = красные, дальние = синие
        int r = (int) Math.round(255 * (1.0 - t));
        int g = 0;
        int b = (int) Math.round(255 * t);

        return new Color(r, g, b);
    }
}