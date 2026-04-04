package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.image.BufferedImage;
import java.util.Random;

public class GlassFilter implements Filter {


    public enum GlassType {
        SHATTERED("Разбитое стекло", "Случайное смещение пикселей, создающее эффект трещин");

        private final String displayName;
        private final String description;

        GlassType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }


        @Override
        public String toString() {
            return displayName;
        }
    }

    private GlassType type;
    private int blockSize;       //(3-50)
    private float intensity;     // интенсивность эффекта (0.5-2.0)
    private Random random;


    public GlassFilter() {
        this(GlassType.SHATTERED, 10, 1.0f);
    }

    public GlassFilter(GlassType type, int blockSize, float intensity) {
        this.type = type;
        this.blockSize = Math.min(50, Math.max(3, blockSize));
        this.intensity = Math.min(2.0f, Math.max(0.5f, intensity));
        this.random = new Random();
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();

        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);


        applyShatteredGlass(input, output);

        return output;
    }


    private void applyShatteredGlass(BufferedImage input, BufferedImage output) {
        int width = input.getWidth();
        int height = input.getHeight();
        int maxOffset = (int)(blockSize * intensity);
        maxOffset = Math.max(1, maxOffset);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int offsetX = random.nextInt(maxOffset * 2 + 1) - maxOffset;
                int offsetY = random.nextInt(maxOffset * 2 + 1) - maxOffset;

                int nx = x + offsetX;
                int ny = y + offsetY;

                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    output.setRGB(x, y, input.getRGB(nx, ny));
                } else {
                    output.setRGB(x, y, input.getRGB(x, y));
                }
            }
        }
    }



    @Override
    public String getName() {
        return "Эффект стекла: " + type.getDisplayName() +
                " (размер: " + blockSize + ", сила: " + String.format("%.1f", intensity) + ")";
    }
}