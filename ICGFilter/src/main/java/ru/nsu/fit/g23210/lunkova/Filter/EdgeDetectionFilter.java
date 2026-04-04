package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;


public class EdgeDetectionFilter implements Filter {


    public enum Operator {
        ROBERTS("Робертс"),
        SOBEL("Собель");

        private final String displayName;

        Operator(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private Operator operator;
    private int threshold;

    public EdgeDetectionFilter() {
        this(Operator.SOBEL, 30);
    }

    public EdgeDetectionFilter(Operator operator, int threshold) {
        this.operator = operator;
        this.threshold = Math.min(255, Math.max(0, threshold));
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();

        BufferedImage grayImage = new BlackWhiteFilter().apply(input);

        int[][] gradients;

        if (operator == Operator.ROBERTS) {
            gradients = applyRoberts(grayImage);
        } else {
            gradients = applySobel(grayImage);
        }


        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gradient = gradients[y][x];

                int value = (gradient > threshold) ? 255 : 0;
                int rgb = (value << 16) | (value << 8) | value;
                output.setRGB(x, y, rgb);
            }
        }

        return output;
    }


    private int[][] applyRoberts(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[][] gradients = new int[height][width];


        // Gx = [[1, 0],  Gy = [[0, 1],
        //       [0, -1]]       [-1, 0]]

        for (int y = 0; y < height - 1; y++) {
            for (int x = 0; x < width - 1; x++) {
                int p00 = getGrayValue(image, x, y);
                int p01 = getGrayValue(image, x, y + 1);
                int p10 = getGrayValue(image, x + 1, y);
                int p11 = getGrayValue(image, x + 1, y + 1);

                int gx = p00 - p11;
                int gy = p01 - p10;
                int gradient = (int) Math.sqrt(gx * gx + gy * gy);

                gradient = Math.min(255, gradient);
                gradients[y][x] = gradient;
            }
        }
        return gradients;
    }


    private int[][] applySobel(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[][] gradients = new int[height][width];

        // Ядра Собеля:
        // Gx = [[-1, 0, 1],    Gy = [[-1, -2, -1],
        //       [-2, 0, 2],          [ 0,  0,  0],
        //       [-1, 0, 1]]          [ 1,  2,  1]]

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int[][] window = new int[3][3];
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        window[ky + 1][kx + 1] = getGrayValue(image, x + kx, y + ky);
                    }
                }

                int gx = -window[0][0] + window[0][2] +
                        -2 * window[1][0] + 2 * window[1][2] +
                        -window[2][0] + window[2][2];

                int gy = -window[0][0] - 2 * window[0][1] - window[0][2] +
                        window[2][0] + 2 * window[2][1] + window[2][2];


                int gradient = (int) Math.sqrt(gx * gx + gy * gy);


                gradient = Math.min(255, gradient);
                gradients[y][x] = gradient;
            }
        }

        return gradients;
    }


    private int getGrayValue(BufferedImage image, int x, int y) {
        int rgb = image.getRGB(x, y);
        return rgb & 0xFF;  // Для оттенков серого
    }

    @Override
    public String getName() {
        return operator.getDisplayName() + " (порог: " + threshold + ")";
    }
}