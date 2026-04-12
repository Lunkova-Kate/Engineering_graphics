package ru.nsu.fit.g23210.lunkova.ui;

import javax.swing.*;
import java.awt.*;

public class RenderPanel extends JPanel {
    private boolean showAxes = true;
    private double rotationX = 0, rotationY = 0, rotationZ = 0;

    public RenderPanel() {
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(800, 600));
    }

    public void setShowAxes(boolean show) {
        this.showAxes = show;
    }

    public void resetRotation() {
        rotationX = rotationY = rotationZ = 0;
        repaint();
    }

    public void updateScene() {
        // Здесь будет обновление из редактора
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.drawString("3D Wireframe", 50, 50);

        if (showAxes) {
            drawAxes(g2);
        }
    }

    private void drawAxes(Graphics2D g2) {
        int margin = 50;
        int cx = margin;
        int cy = getHeight() - margin;

        g2.setColor(Color.RED);
        g2.drawLine(cx, cy, cx + 50, cy);
        g2.drawString("X", cx + 55, cy + 5);

        g2.setColor(Color.GREEN);
        g2.drawLine(cx, cy, cx, cy - 50);
        g2.drawString("Y", cx - 10, cy - 55);

        g2.setColor(Color.BLUE);
        g2.drawLine(cx, cy, cx - 30, cy - 30);
        g2.drawString("Z", cx - 40, cy - 35);
    }
}