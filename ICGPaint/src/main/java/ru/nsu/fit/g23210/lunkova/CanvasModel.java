package ru.nsu.fit.g23210.lunkova;


import java.awt.*;
import java.awt.image.BufferedImage;

public class CanvasModel {
    private BufferedImage image;
    private boolean dirty = false;

    public CanvasModel(BufferedImage initial) {
        this.image = initial;
    }


    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage newImage) {
        this.image = newImage;
        dirty = false;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public void markSaved() {
        dirty = false;
    }

    public void clear(Color background) {
        Graphics2D g = image.createGraphics();
        g.setColor(background);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.dispose();
        dirty = true;
    }
}
