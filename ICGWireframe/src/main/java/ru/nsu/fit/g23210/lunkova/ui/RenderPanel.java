package ru.nsu.fit.g23210.lunkova.ui;

import ru.nsu.fit.g23210.lunkova.model.builder.Matrix4;
import ru.nsu.fit.g23210.lunkova.model.segment.Point3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Point4D;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RenderPanel extends JPanel {
    private boolean showAxes = true;
    private double rotationX = Math.toRadians(20);
    private double rotationY = Math.toRadians(30);
    private double rotationZ = 0;
    private int lastMouseX;
    private int lastMouseY;
    private boolean dragging = false;

    private double zn = 1.0;
    private double zf = 10.0;
    private double sw = 2.0;
    private double sh = 2.0;

    private static final double MIN_ZN = 0.2;
    private static final double MAX_ZN = 10.0;
    private static final double ZN_STEP = 0.1;

    private final Point3D pCam = new Point3D(-10.0, 0.0, 0.0);
    private final Point3D pView = new Point3D(10.0, 0.0, 0.0);
    private final Point3D vUp = new Point3D(0.0, 1.0, 0.0);

    private static final int DEPTH_LUT_SIZE = 256;
    private final int[] depthRGB = new int[DEPTH_LUT_SIZE];

    private BufferedImage frameBuffer;
    private int[] pixels;
    private int bufferW = -1;
    private int bufferH = -1;

    private List<Segment3D> segments = new ArrayList<>();

    private static class PreparedSegment {
        int x1;
        int y1;
        int x2;
        int y2;
        double z1;
        double z2;
        double depth;

        PreparedSegment(int x1, int y1, int x2, int y2,
                        double z1, double z2, double depth) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.z1 = z1;
            this.z2 = z2;
            this.depth = depth;
        }
    }

    private static class ProjectedPoint {
        int x;
        int y;

        ProjectedPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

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
                    zn = Math.min(MAX_ZN, zn + ZN_STEP);
                } else if (notches > 0) {
                    zn = Math.max(MIN_ZN, zn - ZN_STEP);
                }

                repaint();
            }
        });

        initDepthLUT();
    }

    public void setShowAxes(boolean show) {
        this.showAxes = show;
        repaint();
    }

    private void initDepthLUT() {
        for (int i = 0; i < DEPTH_LUT_SIZE; i++) {
            double t = i / (double) (DEPTH_LUT_SIZE - 1);

            int r = (int) Math.round(255 * (1.0 - t));
            int g = 0;
            int b = (int) Math.round(255 * t);

            depthRGB[i] = new Color(r, g, b).getRGB();
        }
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

        ensureBuffer();
        drawWireframeToBuffer();
        g.drawImage(frameBuffer, 0, 0, null);

        if (showAxes) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawAxes3D(g2);
        }
    }

    private void ensureBuffer() {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());

        if (frameBuffer == null || w != bufferW || h != bufferH) {
            bufferW = w;
            bufferH = h;
            frameBuffer = new BufferedImage(bufferW, bufferH, BufferedImage.TYPE_INT_RGB);
            pixels = ((DataBufferInt) frameBuffer.getRaster().getDataBuffer()).getData();
        }

        Arrays.fill(pixels, Color.WHITE.getRGB());
    }

    private void drawWireframeToBuffer() {
        if (segments == null || segments.isEmpty()) {
            return;
        }

        double aspect = bufferW / (double) bufferH;
        sh = sw / aspect;

        Matrix4 model = buildRotationMatrix();
        Matrix4 view = Matrix4.lookAt(pCam, pView, vUp);
        Matrix4 projection = Matrix4.perspectiveFrustum(zn, zf, sw, sh);

        Matrix4 worldToClip = projection.multiply(view).multiply(model);
        Matrix4 worldToView = view.multiply(model);

        List<PreparedSegment> prepared = new ArrayList<>(segments.size());

        double minDepth = Double.POSITIVE_INFINITY;
        double maxDepth = Double.NEGATIVE_INFINITY;

        for (Segment3D seg : segments) {
            Point3D viewP1 = worldToView.transform(seg.p1);
            Point3D viewP2 = worldToView.transform(seg.p2);

            ProjectedPoint screenP1 = project(seg.p1, worldToClip, bufferW, bufferH);
            ProjectedPoint screenP2 = project(seg.p2, worldToClip, bufferW, bufferH);

            if (screenP1 == null || screenP2 == null) {
                continue;
            }

            double depth = segmentDepth(viewP1.z, viewP2.z);
            minDepth = Math.min(minDepth, depth);
            maxDepth = Math.max(maxDepth, depth);

            prepared.add(new PreparedSegment(
                    screenP1.x, screenP1.y,
                    screenP2.x, screenP2.y,
                    viewP1.z, viewP2.z,
                    depth
            ));
        }

        if (prepared.isEmpty()) {
            return;
        }

        if (maxDepth - minDepth < 1e-9) {
            maxDepth = minDepth + 1e-9;
        }

        for (PreparedSegment seg : prepared) {
            drawLineBresenhamDepth(
                    seg.x1, seg.y1,
                    seg.x2, seg.y2,
                    seg.z1, seg.z2,
                    minDepth, maxDepth
            );
        }
    }

    private Matrix4 buildRotationMatrix() {
        Matrix4 rx = Matrix4.rotationX(rotationX);
        Matrix4 ry = Matrix4.rotationY(rotationY);
        Matrix4 rz = Matrix4.rotationZ(rotationZ);

        return rz.multiply(ry).multiply(rx);
    }


    private void drawLineBresenhamDepth(int x1, int y1,
                                        int x2, int y2,
                                        double z1, double z2,
                                        double minDepth,
                                        double maxDepth) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);

        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;

        int err = dx - dy;
        int steps = Math.max(dx, dy);
        int step = 0;

        int x = x1;
        int y = y1;

        while (true) {
            double t = steps == 0 ? 0.0 : step / (double) steps;
            putPixel(x, y, getDepthRgb(z1 + (z2 - z1) * t, minDepth, maxDepth));

            if (x == x2 && y == y2) {
                break;
            }

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }

            step++;
        }
    }

    private int getDepthRgb(double z, double minDepth, double maxDepth) {
        double depth = -z;
        double t = (depth - minDepth) / (maxDepth - minDepth);

        if (t < 0.0) {
            t = 0.0;
        } else if (t > 1.0) {
            t = 1.0;
        }

        int idx = (int) Math.round(t * (DEPTH_LUT_SIZE - 1));
        return depthRGB[idx];
    }

    private void putPixel(int x, int y, int rgb) {
        if (x < 0 || y < 0 || x >= bufferW || y >= bufferH) {
            return;
        }
        pixels[y * bufferW + x] = rgb;
    }

    private ProjectedPoint project(Point3D p, Matrix4 worldToClip, int width, int height) {
        Point4D clip = worldToClip.transform(new Point4D(p.x, p.y, p.z, 1.0));

        if (Math.abs(clip.w) < 1e-9) {
            return null;
        }

        double ndcX = clip.x / clip.w;
        double ndcY = clip.y / clip.w;
        double ndcZ = clip.z / clip.w;

        // Оставляю твой мягкий отсев, чтобы модель не пропадала слишком резко.
        if (ndcX < -10 || ndcX > 10 || ndcY < -10 || ndcY > 10 || ndcZ < -10 || ndcZ > 10) {
            return null;
        }

        int screenX = (int) Math.round((ndcX + 1.0) * 0.5 * width);
        int screenY = (int) Math.round((1.0 - ndcY) * 0.5 * height);

        return new ProjectedPoint(screenX, screenY);
    }

    private void drawAxes3D(Graphics2D g2) {
        int originX = 70;
        int originY = getHeight() - 70;
        double axisScale = 40.0;

        Matrix4 rotationMatrix = buildRotationMatrix();

        Point3D xAxis = rotationMatrix.transform(new Point3D(1.0, 0.0, 0.0));
        Point3D yAxis = rotationMatrix.transform(new Point3D(0.0, 1.0, 0.0));
        Point3D zAxis = rotationMatrix.transform(new Point3D(0.0, 0.0, 1.0));

        int x0 = originX;
        int y0 = originY;

        int xX = (int) Math.round(originX + xAxis.x * axisScale);
        int yX = (int) Math.round(originY - xAxis.y * axisScale);

        int xY = (int) Math.round(originX + yAxis.x * axisScale);
        int yY = (int) Math.round(originY - yAxis.y * axisScale);

        int xZ = (int) Math.round(originX + zAxis.x * axisScale);
        int yZ = (int) Math.round(originY - zAxis.y * axisScale);

        g2.setColor(Color.RED);
        g2.drawLine(x0, y0, xX, yX);
        g2.drawString("X", xX + 4, yX);

        g2.setColor(Color.GREEN);
        g2.drawLine(x0, y0, xY, yY);
        g2.drawString("Y", xY + 4, yY);

        g2.setColor(Color.BLUE);
        g2.drawLine(x0, y0, xZ, yZ);
        g2.drawString("Z", xZ + 4, yZ);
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
        this.zn = Math.max(MIN_ZN, Math.min(MAX_ZN, zn));
        repaint();
    }

    private double segmentDepth(double z1, double z2) {
        return (-z1 - z2) / 2.0;
    }
}
