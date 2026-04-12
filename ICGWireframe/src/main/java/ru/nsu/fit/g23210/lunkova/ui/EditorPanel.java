package ru.nsu.fit.g23210.lunkova.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class EditorPanel extends JPanel {
    private final List<Point> controlPoints = new ArrayList<>();
    private int draggedIndex = -1;

    public EditorPanel() {
        setPreferredSize(new Dimension(600, 400));
        setBackground(new Color(30, 30, 30));

        // заглушка
        controlPoints.add(new Point(100, 200));
        controlPoints.add(new Point(200, 100));
        controlPoints.add(new Point(300, 150));
        controlPoints.add(new Point(400, 250));
        controlPoints.add(new Point(500, 200));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    draggedIndex = findPoint(e.getPoint());
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    int idx = findPoint(e.getPoint());
                    if (idx >= 0) {
                        controlPoints.remove(idx);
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
                    controlPoints.set(draggedIndex, e.getPoint());
                    repaint();
                }
            }
        });
    }

    private int findPoint(Point p) {
        for (int i = 0; i < controlPoints.size(); i++) {
            Point cp = controlPoints.get(i);
            if (cp.distance(p) < 10) return i;
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


        g2.setColor(Color.GRAY);
        g2.drawLine(40, getHeight() / 2, getWidth() - 40, getHeight() / 2); // U
        g2.drawLine(40, 30, 40, getHeight() - 30); // V
        g2.drawString("U", getWidth() - 30, getHeight() / 2 - 5);
        g2.drawString("V", 20, 30);


        g2.setColor(Color.CYAN);
        for (int i = 0; i < controlPoints.size() - 1; i++) {
            Point p1 = controlPoints.get(i);
            Point p2 = controlPoints.get(i + 1);
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }


        g2.setColor(Color.YELLOW);
        for (Point p : controlPoints) {
            g2.fillOval(p.x - 5, p.y - 5, 10, 10);
        }


        g2.setColor(Color.GREEN);
        g2.drawString("B-сплайн типо..", 200, 50);
    }


//пока заглушкой
    public void addPoint() {

        if (controlPoints.isEmpty()) {
            controlPoints.add(new Point(100, getHeight() / 2));
        } else {
            Point last = controlPoints.get(controlPoints.size() - 1);
            controlPoints.add(new Point(last.x + 50, last.y));
        }
    }

    public void resetToDefault() {
        controlPoints.clear();
        controlPoints.add(new Point(100, 200));
        controlPoints.add(new Point(200, 100));
        controlPoints.add(new Point(300, 150));
        controlPoints.add(new Point(400, 250));
        controlPoints.add(new Point(500, 200));
    }
}
