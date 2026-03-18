package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BlackWhiteFilter implements Filter {
    @Override
    public BufferedImage apply(BufferedImage input) {
        int  width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output  = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color c = new Color(input.getRGB(x, y));
                int gray = (int)(0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue());
                Color gColor = new Color(gray, gray, gray);
                output.setRGB(x, y, gColor.getRGB());
            }
        }

        return output;
    }

    @Override
    public String getName() {
        return "Ч/Б";
    }
}

