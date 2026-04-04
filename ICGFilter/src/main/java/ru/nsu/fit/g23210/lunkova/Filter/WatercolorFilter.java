package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;

public class WatercolorFilter implements Filter {

    private final float sharpeningStrength;
    private final int medianRadius;

    public WatercolorFilter() {
        this(1.0f, 2);
    }

    public WatercolorFilter(float sharpeningStrength, int medianRadius) {
        this.sharpeningStrength = Math.min(2.0f, Math.max(0.5f, sharpeningStrength));
        this.medianRadius = Math.min(3, Math.max(1, medianRadius)); // радиус от 1 до 3
    }


    @Override
    public BufferedImage apply(BufferedImage input) {
        BufferedImage smoothedImage = applyMedianFilter(input);

        SharpeningFilter sharpeningFilter = new SharpeningFilter(sharpeningStrength);
        return sharpeningFilter.apply(smoothedImage);
    }

    private BufferedImage applyMedianFilter(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int windowSize = 2 * medianRadius + 1;
        int numberOfPixels = windowSize * windowSize;
        int medianIndex = numberOfPixels / 2; // серединка

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                ArrayList<Integer> redValues = new ArrayList<>(numberOfPixels);
                ArrayList<Integer> greenValues = new ArrayList<>(numberOfPixels);
                ArrayList<Integer> blueValues = new ArrayList<>(numberOfPixels);
                for (int ky = -medianRadius; ky <= medianRadius; ky++) {
                    for (int kx = -medianRadius; kx <= medianRadius; kx++) {
                        int nx = x + kx;
                        int ny = y + ky;

                       //зеркало, можно ли так?
                        if (nx < 0) {
                            nx = -nx;
                        }
                        if (ny < 0) {
                            ny = -ny;
                        }
                        if (nx >= width) {
                            nx = 2 * (width - 1) - nx;
                        }
                        if (ny >= height) {
                            ny = 2 * (height - 1) - ny;
                        }

                        int rgb = input.getRGB(nx, ny);
                        Color color = new Color(rgb);

                        redValues.add(color.getRed());
                        greenValues.add(color.getGreen());
                        blueValues.add(color.getBlue());
                    }
                }

                Collections.sort(redValues);
                Collections.sort(greenValues);
                Collections.sort(blueValues);

                int medianRed = redValues.get(medianIndex);
                int medianGreen = greenValues.get(medianIndex);
                int medianBlue = blueValues.get(medianIndex);

                output.setRGB(x, y, new Color(medianRed, medianGreen, medianBlue).getRGB());
            }
        }

        return output;
    }

    @Override
    public String getName() {
        int windowSize = 2 * medianRadius + 1;
        return "Акварельный фильтр (окно: " + windowSize + "x" + windowSize +
                ", резкость: " + String.format("%.1f", sharpeningStrength) + ")";
    }
}