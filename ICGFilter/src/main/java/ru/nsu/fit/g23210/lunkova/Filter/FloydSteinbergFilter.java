package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class FloydSteinbergFilter implements Filter{
    private int redLevels;
    private int greenLevels;
    private int blueLevels;

    public FloydSteinbergFilter() {
        this(2, 2, 2);
    }

    public FloydSteinbergFilter(int redLevels, int greenLevels, int blueLevels) {
        this.redLevels = Math.min(128, Math.max(2, redLevels));
        this.greenLevels = Math.min(128, Math.max(2, greenLevels));
        this.blueLevels = Math.min(128, Math.max(2, blueLevels));
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();

        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                output.setRGB(x, y, input.getRGB(x, y));
            }
        }

        double[][] errorRed = new double[height][width];
        double[][] errorGreen = new double[height][width];
        double[][] errorBlue = new double[height][width];

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                Color color = new Color(output.getRGB(x, y));
                //  ошибку от предыдущих пикселейш
                int originalRed = color.getRed() + (int) errorRed[y][x];
                int originalGreen = color.getGreen() + (int) errorGreen[y][x];
                int originalBlue = color.getBlue() + (int) errorBlue[y][x];

                originalRed = Math.min(255, Math.max(0, originalRed));
                originalGreen = Math.min(255, Math.max(0, originalGreen));
                originalBlue = Math.min(255, Math.max(0, originalBlue));

                int newRed = quantize(originalRed, redLevels);
                int newGreen = quantize(originalGreen, greenLevels);
                int newBlue = quantize(originalBlue, blueLevels);

                output.setRGB(x, y, new Color(newRed, newGreen, newBlue).getRGB());

                int errorRedValue = originalRed - newRed;
                int errorGreenValue = originalGreen - newGreen;
                int errorBlueValue = originalBlue - newBlue;

                //    X   +7/16
                // +3/16 +5/16 +1/16

                if (x + 1 < width) {
                    errorRed[y][x + 1] += errorRedValue * 7.0 / 16.0;
                    errorGreen[y][x + 1] += errorGreenValue * 7.0 / 16.0;
                    errorBlue[y][x + 1] += errorBlueValue * 7.0 / 16.0;
                }
                if (x - 1 >= 0 && y + 1 < height) {
                    errorRed[y + 1][x - 1] += errorRedValue * 3.0 / 16.0;
                    errorGreen[y + 1][x - 1] += errorGreenValue * 3.0 / 16.0;
                    errorBlue[y + 1][x - 1] += errorBlueValue * 3.0 / 16.0;
                }
                if (y + 1 < height) {
                    errorRed[y + 1][x] += errorRedValue * 5.0 / 16.0;
                    errorGreen[y + 1][x] += errorGreenValue * 5.0 / 16.0;
                    errorBlue[y + 1][x] += errorBlueValue * 5.0 / 16.0;
                }
                if (x + 1 < width && y + 1 < height) {
                    errorRed[y + 1][x + 1] += errorRedValue * 1.0 / 16.0;
                    errorGreen[y + 1][x + 1] += errorGreenValue * 1.0 / 16.0;
                    errorBlue[y + 1][x + 1] += errorBlueValue * 1.0 / 16.0;
                }

            }
        }
        return output;
    }

    private int quantize(int value, int levels) {
        if (levels == 256) return value;
        int step = 255 / (levels - 1);
        int quantized = Math.round((float) value / step) * step;
        return Math.min(255, Math.max(0, quantized));
    }

    @Override
    public String getName() {
        return "Дизеринг Флойда-Стейнберга (R:" + redLevels +
                " G:" + greenLevels + " B:" + blueLevels + ")";
    }
}
