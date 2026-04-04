package ru.nsu.fit.g23210.lunkova.Filter;

import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.ImageScaler;
import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.ImageScaler.InterpolationType;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RotationFilter implements Filter {

    private double angle;
    private int backgroundColor;
    private InterpolationType interpolationType;

    public RotationFilter() {
        this(0, InterpolationType.BILINEAR);
    }

    public RotationFilter(double angle) {
        this(angle, InterpolationType.BILINEAR);
    }

    public RotationFilter(double angle, InterpolationType interpolationType) {
        this.angle = Math.min(180, Math.max(-180, angle));
        this.backgroundColor = Color.WHITE.getRGB();
        this.interpolationType = interpolationType;
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        if (input == null) return null;

        int width = input.getWidth();
        int height = input.getHeight();

        double rad = Math.toRadians(angle);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        int[] newSize = calculateNewSize(width, height, cos, sin);
        int newWidth = newSize[0];
        int newHeight = newSize[1];

        BufferedImage output = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        g.setColor(new Color(backgroundColor));
        g.fillRect(0, 0, newWidth, newHeight);
        g.dispose();

        int centerX = width / 2;
        int centerY = height / 2;
        int newCenterX = newWidth / 2;
        int newCenterY = newHeight / 2;

        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                double srcX = (x - newCenterX);
                double srcY = (y - newCenterY);

                double rotatedX = srcX * cos + srcY * sin;
                double rotatedY = -srcX * sin + srcY * cos;

                double originalX = rotatedX + centerX;
                double originalY = rotatedY + centerY;

                if (originalX >= 0 && originalX < width && originalY >= 0 && originalY < height) {
                    int rgb = getInterpolatedPixelSafe(input, originalX, originalY);
                    output.setRGB(x, y, rgb);
                }
            }
        }

        return output;
    }


    private int getInterpolatedPixelSafe(BufferedImage image, double x, double y) {
        int width = image.getWidth();
        int height = image.getHeight();

        if (x < 0 || x >= width || y < 0 || y >= height) {
            return backgroundColor;
        }

        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);


        if (x0 >= 0 && x0 < width - 1 && y0 >= 0 && y0 < height - 1) {
            // Есть все 4 пикселя - можно делать интерполяцию
            double dx = x - x0;
            double dy = y - y0;

            int rgb00 = image.getRGB(x0, y0);
            int rgb10 = image.getRGB(x0 + 1, y0);
            int rgb01 = image.getRGB(x0, y0 + 1);
            int rgb11 = image.getRGB(x0 + 1, y0 + 1);

            int r00 = (rgb00 >> 16) & 0xFF;
            int g00 = (rgb00 >> 8) & 0xFF;
            int b00 = rgb00 & 0xFF;

            int r10 = (rgb10 >> 16) & 0xFF;
            int g10 = (rgb10 >> 8) & 0xFF;
            int b10 = rgb10 & 0xFF;

            int r01 = (rgb01 >> 16) & 0xFF;
            int g01 = (rgb01 >> 8) & 0xFF;
            int b01 = rgb01 & 0xFF;

            int r11 = (rgb11 >> 16) & 0xFF;
            int g11 = (rgb11 >> 8) & 0xFF;
            int b11 = rgb11 & 0xFF;


            int r = (int) (r00 * (1 - dx) * (1 - dy) +
                    r10 * dx * (1 - dy) +
                    r01 * (1 - dx) * dy +
                    r11 * dx * dy);
            int g = (int) (g00 * (1 - dx) * (1 - dy) +
                    g10 * dx * (1 - dy) +
                    g01 * (1 - dx) * dy +
                    g11 * dx * dy);
            int b = (int) (b00 * (1 - dx) * (1 - dy) +
                    b10 * dx * (1 - dy) +
                    b01 * (1 - dx) * dy +
                    b11 * dx * dy);


            r = Math.min(255, Math.max(0, r));
            g = Math.min(255, Math.max(0, g));
            b = Math.min(255, Math.max(0, b));

            return (r << 16) | (g << 8) | b;
        } else {

            int nx = (int) Math.round(x);
            int ny = (int) Math.round(y);

            nx = Math.min(width - 1, Math.max(0, nx));
            ny = Math.min(height - 1, Math.max(0, ny));

            return image.getRGB(nx, ny);
        }
    }

    private int[] calculateNewSize(int width, int height, double cos, double sin) {
        double[][] corners = {
                {-width / 2.0, -height / 2.0},
                {width / 2.0, -height / 2.0},
                {width / 2.0, height / 2.0},
                {-width / 2.0, height / 2.0}
        };

        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (double[] corner : corners) {
            double x = corner[0];
            double y = corner[1];

            double rotatedX = x * cos - y * sin;
            double rotatedY = x * sin + y * cos;

            minX = Math.min(minX, rotatedX);
            minY = Math.min(minY, rotatedY);
            maxX = Math.max(maxX, rotatedX);
            maxY = Math.max(maxY, rotatedY);
        }

        int newWidth = (int) Math.ceil(maxX - minX);
        int newHeight = (int) Math.ceil(maxY - minY);

        newWidth = Math.max(1, newWidth + 1);
        newHeight = Math.max(1, newHeight + 1);

        return new int[]{newWidth, newHeight};
    }



    @Override
    public String getName() {
        return "Поворот (" + (int) angle + "°)";
    }
}