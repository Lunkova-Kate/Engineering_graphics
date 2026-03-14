package ru.nsu.fit.g23210.lunkova.Utils;

import ru.nsu.fit.g23210.lunkova.Algorithms.Bresenhem;
import ru.nsu.fit.g23210.lunkova.Algorithms.SpanFill;
import ru.nsu.fit.g23210.lunkova.Algorithms.StampShape;
import ru.nsu.fit.g23210.lunkova.CanvasModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;

public class DrawingPanel extends JPanel {
    private final CanvasModel model;
    private BufferedImage temporaryImage;

    public DrawingPanel(CanvasModel model) {
        this.model = model;

        setPreferredSize(new Dimension(model.getImage().getWidth(), model.getImage().getHeight()));
        setBackground(Color.WHITE);

        temporaryImage = new BufferedImage(
                model.getImage().getWidth(),
                model.getImage().getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );
        clearTemporary();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeIfNeeded();
            }
        });
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(model.getImage(), 0, 0, null);
        g.drawImage(temporaryImage, 0, 0, null);
    }


    private void resizeIfNeeded() {
        Dimension need;
        if (getParent() instanceof JViewport) {
            need = ((JViewport) getParent()).getExtentSize();
        } else {
            need = getSize();
        }

        int targetW = Math.max(model.getImage().getWidth(), need.width);
        int targetH = Math.max(model.getImage().getHeight(), need.height);

        if (targetW == model.getImage().getWidth() && targetH == model.getImage().getHeight()) {
            return;
        }

        BufferedImage old = model.getImage();
        BufferedImage expanded = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = expanded.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, targetW, targetH);
        g.drawImage(old, 0, 0, null);
        g.dispose();
        model.setImage(expanded);
        model.markDirty(); // расширили = изменили!!!!!


        BufferedImage newTemp = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D tg = newTemp.createGraphics();
        tg.drawImage(temporaryImage, 0, 0, null);
        tg.dispose();
        temporaryImage = newTemp;
        clearTemporary();

        setPreferredSize(new Dimension(targetW, targetH));
        revalidate();
        repaint();
    }

    public void clearCanvas() {
        model.clear(Color.WHITE);
        clearTemporary();
        repaint();
    }

    public void fill(int x, int y, Color newColor) {
        SpanFill.spanFill(model.getImage(), x, y, newColor.getRGB());
        model.markDirty();
        repaint();
    }

    public void drawLineBresenham(int x1, int y1, int x2, int y2, Color color, int thickness) {
        if (thickness <= 1) {
            Bresenhem.drawLine(model.getImage(), x1, y1, x2, y2, color);
        } else {
            Graphics2D g2d = model.getImage().createGraphics();
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            g2d.drawLine(x1, y1, x2, y2);
            g2d.dispose();
        }
        model.markDirty();
        repaint();
    }

    public void drawStamp(StampShape stamp, int x, int y, int radius, double rotation, Color color) {
        stamp.draw(model.getImage(), x, y, radius, rotation, color);
        model.markDirty();
        repaint();
    }

    public void drawTemporaryStamp(StampShape stamp, int x, int y, int radius, double rotation, Color color) {
        clearTemporary();
        stamp.draw(temporaryImage, x, y, radius, rotation, color);
        repaint();
    }

    public void clearTemporary() {
        Graphics2D g2d = temporaryImage.createGraphics();
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fillRect(0, 0, temporaryImage.getWidth(), temporaryImage.getHeight());
        g2d.dispose();
    }

    public void onImageReplaced() {
        BufferedImage img = model.getImage();
        setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
        temporaryImage = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        clearTemporary();
        revalidate();
        repaint();
    }
}