package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class OrderedDitheringFilter implements Filter {

    private int redLevels;
    private int greenLevels;
    private int blueLevels;


    private double[][] redMatrix;
    private double[][] greenMatrix;
    private double[][] blueMatrix;

    private int redMatrixSize;
    private int greenMatrixSize;
    private int blueMatrixSize;

    public OrderedDitheringFilter() {
        this(2, 2, 2);
    }

    public OrderedDitheringFilter(int redLevels, int greenLevels, int blueLevels) {
        this.redLevels = Math.min(128, Math.max(2, redLevels));
        this.greenLevels = Math.min(128, Math.max(2, greenLevels));
        this.blueLevels = Math.min(128, Math.max(2, blueLevels));


        updateAllMatrices();
    }

    private int calculateMatrixSize(int levels) {
        int targetSize = 256 / (levels - 1);

        if (targetSize <= 2) return 2;
        if (targetSize <= 4) return 4;
        if (targetSize <= 8) return 8;
        if (targetSize <= 16) return 16;
        return 32;
    }

    private void updateAllMatrices() {

        redMatrixSize = calculateMatrixSize(redLevels);
        greenMatrixSize = calculateMatrixSize(greenLevels);
        blueMatrixSize = calculateMatrixSize(blueLevels);


        redMatrix = createBayerMatrix(redMatrixSize);
        greenMatrix = createBayerMatrix(greenMatrixSize);
        blueMatrix = createBayerMatrix(blueMatrixSize);
    }


    private double[][] createBayerMatrix(int size) {
        double[][] base = {
                {0, 2},
                {3, 1}
        };

        while (base.length < size) {
            base = expandBayerMatrix(base);
        }

        double[][] result = new double[size][size];
        double maxValue = size * size;

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                result[i][j] = (base[i][j] + 0.5) / maxValue;
            }
        }

        return result;
    }

    /**
     [4M+0, 4M+2]
     [4M+3, 4M+1]
     */
    private double[][] expandBayerMatrix(double[][] m) {
        int n = m.length;
        int newSize = n * 2;
        double[][] result = new double[newSize][newSize];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double val = m[i][j];
                result[i][j] = 4 * val + 0;
                result[i][j + n] = 4 * val + 2;
                result[i + n][j] = 4 * val + 3;
                result[i + n][j + n] = 4 * val + 1;
            }
        }

        return result;
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();

        // (на случай, если уровни изменились)
        updateAllMatrices();

        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int redStep = 255 / (redLevels - 1);
        int greenStep = 255 / (greenLevels - 1);
        int blueStep = 255 / (blueLevels - 1);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(input.getRGB(x, y));


                double redThreshold = redMatrix[y % redMatrixSize][x % redMatrixSize];
                double greenThreshold = greenMatrix[y % greenMatrixSize][x % greenMatrixSize];
                double blueThreshold = blueMatrix[y % blueMatrixSize][x % blueMatrixSize];

                int red = quantizeWithDither(color.getRed(), redLevels, redStep, redThreshold);
                int green = quantizeWithDither(color.getGreen(), greenLevels, greenStep, greenThreshold);
                int blue = quantizeWithDither(color.getBlue(), blueLevels, blueStep, blueThreshold);

                output.setRGB(x, y, new Color(red, green, blue).getRGB());
            }
        }

        return output;
    }

    private int quantizeWithDither(int value, int levels, int step, double threshold) {
        if (levels == 256) return value;

        double normalizedValue = value / 255.0;

        double ditheredValue = normalizedValue + (threshold - 0.5) / (levels - 1);

        ditheredValue = Math.min(1.0, Math.max(0.0, ditheredValue));

        int quantized = (int) (ditheredValue * (levels - 1) + 0.5);

        return quantized * step;
    }

    @Override
    public String getName() {
        return "Упорядоченный дизеринг (R:" + redLevels +
                " G:" + greenLevels + " B:" + blueLevels +
                ", матрицы: " + redMatrixSize + "x" + redMatrixSize +
                ", " + greenMatrixSize + "x" + greenMatrixSize +
                ", " + blueMatrixSize + "x" + blueMatrixSize + ")";
    }

}