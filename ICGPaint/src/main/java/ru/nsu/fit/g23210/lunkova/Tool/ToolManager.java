package ru.nsu.fit.g23210.lunkova.Tool;

import ru.nsu.fit.g23210.lunkova.Algorithms.StampShape;
import ru.nsu.fit.g23210.lunkova.Utils.DrawingPanel;

import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ToolManager {
    private Tool currentTool;
    private Color currentColor;
    private final DrawingPanel drawingPanel;

    private Point lineStartPoint = null;
    private boolean isDrawingLine = false;

    private int lineThickness = 1;
    private int stampRadius = 50;
    private int stampVertices = 6;
    private double stampRotation = 0;
    private boolean stampIsStar = false;

    private StampShape currentStamp;

    private final List<ColorChangeListener> colorListeners = new ArrayList<>();

    public ToolManager(DrawingPanel panel) {
        this.drawingPanel = panel;
        this.currentTool = Tool.LINE;
        this.currentColor = Color.BLACK;
        this.currentStamp = new StampShape(stampVertices, stampIsStar);

        setupMouseListeners();
    }

    private void setupMouseListeners() {
        MouseHandler handler = new MouseHandler();
        drawingPanel.addMouseListener(handler);
        drawingPanel.addMouseMotionListener(handler);
    }

    private class MouseHandler extends MouseInputAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            handleMousePress(e);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            handleMouseRelease(e);
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            handleMouseMove(e);
        }

//        @Override
//        public void mouseDragged(MouseEvent e) {
//            handleMouseDrag(e);
//        }
    }

    private void handleMousePress(MouseEvent e) {
        Point p = e.getPoint();

        switch (currentTool) {
            case LINE:
                handleLinePress(p);
                break;
            case STAMP:
                drawingPanel.drawStamp(currentStamp, p.x, p.y, stampRadius, stampRotation, currentColor);
                break;
            case FILL:
                drawingPanel.fill(p.x, p.y, currentColor);
                break;
        }
    }

    private void handleLinePress(Point p) {
        if (!isDrawingLine || lineStartPoint == null) {
            lineStartPoint = p;
            isDrawingLine = true;
        } else {
            drawingPanel.drawLineBresenham(
                    lineStartPoint.x, lineStartPoint.y,
                    p.x, p.y,
                    currentColor, lineThickness
            );
            lineStartPoint = null;
            isDrawingLine = false;
        }
    }

    public void resetLine() {
        lineStartPoint = null;
        isDrawingLine = false;
    }

    private void handleMouseRelease(MouseEvent e) {
        if (currentTool == Tool.STAMP) {
            drawingPanel.clearTemporary();
            drawingPanel.repaint();
        }
    }

    private void handleMouseMove(MouseEvent e) {
        if (currentTool == Tool.STAMP) {
            Point p = e.getPoint();
            drawingPanel.drawTemporaryStamp(currentStamp, p.x, p.y, stampRadius, stampRotation, currentColor);
        }
    }

//    private void handleMouseDrag(MouseEvent e) {
//        if (currentTool == Tool.STAMP) {
//            Point p = e.getPoint();
//            drawingPanel.drawTemporaryStamp(currentStamp, p.x, p.y, stampRadius, stampRotation, currentColor);
//        }
//    }



    public void setCurrentTool(Tool tool) {
        this.currentTool = tool;
        if (tool != Tool.STAMP) {
            drawingPanel.clearTemporary();
            drawingPanel.repaint();
        }
    }

    public Color getCurrentColor() {
        return currentColor;
    }

    public void setCurrentColor(Color color) {
        this.currentColor = color;
        for (ColorChangeListener listener : colorListeners) {
            listener.onColorChanged(color);
        }
    }

    public void addColorChangeListener(ColorChangeListener listener) {
        colorListeners.add(listener);
    }

    public int getLineThickness() {
        return lineThickness;
    }

    public void setLineThickness(int thickness) {
        this.lineThickness = thickness;
    }

    public int getStampRadius() {
        return stampRadius;
    }

    public int getStampVertices() {
        return stampVertices;
    }

    public double getStampRotation() {
        return stampRotation;
    }

    public boolean isStampStar() {
        return stampIsStar;
    }

    public void setStampParams(int radius, int vertices, double rotation, boolean isStar) {
        this.stampRadius = radius;
        this.stampVertices = vertices;
        this.stampRotation = rotation;
        this.stampIsStar = isStar;
        rebuildStamp();
    }

    private void rebuildStamp() {
        this.currentStamp = new StampShape(stampVertices, stampIsStar);
    }

    public interface ColorChangeListener {
        void onColorChanged(Color newColor);
    }
}