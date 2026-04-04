package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class SharpeningFilter implements Filter {

    private static final float[][] BASE_KERNEL = {{0, -1, 0}, {-1, 5, -1}, {0, -1, 0}};
    private final float strength;

    public SharpeningFilter() {
        this(1.0f);
    }

    public SharpeningFilter(float strength) {
        this.strength = Math.min(2.0f, Math.max(0.5f, strength));
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int radius = 1; //3x3

        // new_kernel = 1 + (base_kernel - 1) * strength
        float[][] kernel = new float[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == 1 && j == 1) {
                    kernel[i][j] = 1 + (BASE_KERNEL[i][j] - 1) * strength;// центр
                } else {
                    kernel[i][j] = BASE_KERNEL[i][j] * strength;
                }
            }
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float sumRed = 0, sumGreen = 0, sumBlue = 0;

                for (int ky = -radius; ky <= radius; ky++) {
                    for (int kx = -radius; kx <= radius; kx++) {
                        int nx = x + kx;
                        int ny = y + ky;

                        if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                            int rgb = input.getRGB(nx, ny);
                            Color color = new Color(rgb);
                            int red = color.getRed();
                            int green = color.getGreen();
                            int blue = color.getBlue();

                            float weight = kernel[ky + radius][kx + radius];
                            sumRed += red * weight;
                            sumGreen += green * weight;
                            sumBlue += blue * weight;
                        }
                    }
                }
                int newRed = Math.min(255, Math.max(0, (int) sumRed));
                int newGreen = Math.min(255, Math.max(0, (int) sumGreen));
                int newBlue = Math.min(255, Math.max(0, (int) sumBlue));

                output.setRGB(x, y, new Color(newRed, newGreen, newBlue).getRGB());
            }
        }

        return output;
    }

    @Override
    public String getName() {
        return "Повышение резкости (сила: " + String.format("%.1f", strength) + ")";
    }
}