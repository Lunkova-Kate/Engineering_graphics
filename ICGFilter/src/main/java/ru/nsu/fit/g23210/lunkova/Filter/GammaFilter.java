package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;


public class GammaFilter implements Filter {

    private double gamma;
    private int[] gammaTable;

    public GammaFilter() {
        this(1.0);
    }

    public GammaFilter(double gamma) {
        if (gamma < 0.1) gamma = 0.1;
        if (gamma > 10.0) gamma = 10.0;
        this.gamma = gamma;

        buildGammaTable();
    }


    private void buildGammaTable() {
        gammaTable = new int[256];

        for (int i = 0; i < 256; i++) {
            double normalized = i / 255.0;
            double corrected = Math.pow(normalized, gamma);
            int newValue = (int) (corrected * 255.0 + 0.5);

            gammaTable[i] = Math.min(255, Math.max(0, newValue));
        }
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        if (input == null) return null;

        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(input.getRGB(x, y));

                int red = gammaTable[color.getRed()];
                int green = gammaTable[color.getGreen()];
                int blue = gammaTable[color.getBlue()];

                output.setRGB(x, y, new Color(red, green, blue).getRGB());
            }
        }

        return output;
    }

    @Override
    public String getName() {
        return "Гамма-коррекция (γ=" + String.format("%.2f", gamma) + ")";
    }
}