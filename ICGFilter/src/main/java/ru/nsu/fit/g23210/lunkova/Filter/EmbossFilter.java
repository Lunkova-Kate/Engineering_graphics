package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class EmbossFilter implements Filter {

    public enum Direction {
        NORTH("Север", new float[][]{
                {-1, -1, -1},
                { 0,  0,  0},
                { 1,  1,  1}
        }),
        NORTHEAST("Северо-восток", new float[][]{
                {-1, -1,  0},
                {-1,  0,  1},
                { 0,  1,  1}
        }),
        EAST("Восток", new float[][]{
                {-1, 0, 1},
                {-1, 0, 1},
                {-1, 0, 1}
        }),
        SOUTHEAST("Юго-восток", new float[][]{
                { 0,  1,  1},
                {-1,  0,  1},
                {-1, -1,  0}
        }),
        SOUTH("Юг", new float[][]{
                { 1,  1,  1},
                { 0,  0,  0},
                {-1, -1, -1}
        }),
        SOUTHWEST("Юго-запад", new float[][]{
                { 1,  1,  0},
                { 1,  0, -1},
                { 0, -1, -1}
        }),
        WEST("Запад", new float[][]{
                { 1, 0, -1},
                { 1, 0, -1},
                { 1, 0, -1}
        }),
        NORTHWEST("Северо-запад", new float[][]{
                { 0, -1, -1},
                { 1,  0, -1},
                { 1,  1,  0}
        });

        private final String displayName;
        private final float[][] kernel;

        Direction(String displayName, float[][] kernel) {
            this.displayName = displayName;
            this.kernel = kernel;
        }

        public String getDisplayName() { return displayName; }
        public float[][] getKernel() { return kernel; }
    }

    private Direction direction;
    private float intensity;

    public EmbossFilter() {
        this(Direction.NORTHWEST, 1.0f);
    }

    public EmbossFilter(Direction direction, float intensity) {
        this.direction = direction;
        this.intensity = Math.min(2.0f, Math.max(0.5f, intensity));
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        float[][] kernel = direction.getKernel();
        int kernelSize = kernel.length;      // 3
        int offset = kernelSize / 2;         // 1

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float sumR = 0, sumG = 0, sumB = 0;

                for (int ky = -offset; ky <= offset; ky++) {
                    for (int kx = -offset; kx <= offset; kx++) {
                        int nx = x + kx;
                        int ny = y + ky;
                        if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                            int rgb = input.getRGB(nx, ny);
                            float weight = kernel[ky + offset][kx + offset];
                            Color color = new Color(rgb);
                            sumR += color.getRed() * weight;
                            sumG += color.getGreen() * weight;
                            sumB += color.getBlue() * weight;
                        }
                    }
                }


                int r = (int)(sumR + 128);
                int g = (int)(sumG + 128);
                int b = (int)(sumB + 128);

                r = Math.min(255, Math.max(0, r));
                g = Math.min(255, Math.max(0, g));
                b = Math.min(255, Math.max(0, b));


                int gray = (int)((r + g + b) /3.0);

                gray = (int)(128 + (gray - 128) * intensity);
                gray = Math.min(255, Math.max(0, gray));


                Color grayColor = new Color(gray, gray, gray);
                output.setRGB(x, y, grayColor.getRGB());

            }
        }

        return output;
    }


    @Override
    public String getName() {
        return "Тиснение (" + direction.getDisplayName() + ", сила: " + String.format("%.1f", intensity) + ")";
    }
}