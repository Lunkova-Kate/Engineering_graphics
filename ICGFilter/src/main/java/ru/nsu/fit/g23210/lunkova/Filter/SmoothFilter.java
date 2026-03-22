package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class SmoothFilter implements Filter {
    private int kernelSize;

    public SmoothFilter() {
        this(3);
    }

    public SmoothFilter(int kernelSize) {
        if (kernelSize < 3) {
            kernelSize = 3;
        }
        if (kernelSize > 11) {
            kernelSize = 11;
        }
        if ((kernelSize % 2) == 0) {
            ++kernelSize;
        }
        this.kernelSize = kernelSize;
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        int radius = (kernelSize - 1) / 2;
        int windowsize = (radius * 2) + 1;
        double[][] weights = createGaussweight(windowsize);
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                double sumR = 0, sumG = 0, sumB = 0;
                double sumWeight = 0;

                for (int dy = -radius; dy <= radius; ++dy) {
                    for (int dx = -radius; dx <= radius; ++dx) {
                        int nx = x + dx;
                        int ny = y + dy;

                        if (nx >= 0 && nx < width && ny >= 0 && ny < height) { //!!!
                            Color color = new Color(input.getRGB(nx, ny));
                            double weight = weights[dy + radius][dx + radius];

                            sumR += color.getRed() * weight;
                            sumG += color.getGreen() * weight;
                            sumB += color.getBlue() * weight;
                            sumWeight += weight;
                        }
                    }
                }
                int avgRed = (int) (sumR / sumWeight);
                int avgGreen = (int) (sumG / sumWeight);
                int avgBlue = (int) (sumB / sumWeight);

                output.setRGB(x, y, new Color(avgRed, avgGreen, avgBlue).getRGB());
            }
        }
        return output;

    }

    //e^(-(x² + y²) / (2σ²)) сигма -  параметр размытости
    private double[][] createGaussweight(int windowSize) {
        double[][] weightsInMatrix = new double[windowSize][windowSize];
        double sigma = windowSize / 3.0;
        int center = windowSize / 2;
        double sum = 0;

        for (int i = 0; i < windowSize; ++i) {
            for (int j = 0; j < windowSize; ++j) {
                int x = i - center; //расстояние от центра
                int y = j - center;
                weightsInMatrix[i][j] = Math.exp(-(x * x + y * y) / (2 * sigma * sigma));
                sum += weightsInMatrix[i][j];
            }
        }
        for (int i = 0; i < windowSize; i++) {
            for (int j = 0; j < windowSize; j++) {
                weightsInMatrix[i][j] /= sum;
            }
        }

        return weightsInMatrix;
    }


    @Override
    public String getName() {
        return "Сглаживание (" + kernelSize + "x" + kernelSize + ")";

    }

}

