package ru.nsu.fit.g23210.lunkova.MainWindow.Settings;

import java.awt.*;
import java.awt.image.BufferedImage;


public class ImageScaler {

    public enum InterpolationType {
        NEAREST_NEIGHBOR("Ближайший сосед", Image.SCALE_REPLICATE),
        BILINEAR("Билинейная", Image.SCALE_SMOOTH),
        BICUBIC("Бикубическая", Image.SCALE_AREA_AVERAGING);

        private final String displayName;
        private final int scalingHint;

        InterpolationType(String displayName, int scalingHint) {
            this.displayName = displayName;
            this.scalingHint = scalingHint;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getScalingHint() {
            return scalingHint;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }


    public static BufferedImage scale(BufferedImage src, int newWidth, int newHeight,
                                      InterpolationType type) {
        if (src == null) return null;
        if (newWidth <= 0 || newHeight <= 0) return null;


        Image scaledImage = src.getScaledInstance(newWidth, newHeight, type.getScalingHint());


        BufferedImage result = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = result.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, null);
        g2d.dispose();

        return result;
    }

}