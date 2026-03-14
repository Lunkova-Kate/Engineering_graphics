package ru.nsu.fit.g23210.lunkova.Algorithms;


import java.awt.*;
import java.awt.image.BufferedImage;

public class Bresenhem {

    public static void drawLine(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int octant = determineOctant(x1, x2, y1, y2);

        switch (octant) {
            case 1: drawOctant1(image, x1, y1, x2, y2, color); break;
            case 2: drawOctant2(image, x1, y1, x2, y2, color); break;
            case 3: drawOctant3(image, x1, y1, x2, y2, color); break;
            case 4: drawOctant4(image, x1, y1, x2, y2, color); break;
            case 5: drawOctant5(image, x1, y1, x2, y2, color); break;
            case 6: drawOctant6(image, x1, y1, x2, y2, color); break;
            case 7: drawOctant7(image, x1, y1, x2, y2, color); break;
            case 8: drawOctant8(image, x1, y1, x2, y2, color); break;
            default: setPixel(image, x1, y1, color);
        }
    }

    public static int determineOctant(int x1, int x2, int y1, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        if (dx == 0 && dy == 0) return -1;

        int absDx = Math.abs(dx);
        int absDy = Math.abs(dy);

        if (dx >= 0 && dy >= 0) {
            return (absDy <= absDx) ? 1 : 2;
        } else if (dx < 0 && dy >= 0) {
            return (absDy <= absDx) ? 4 : 3;
        } else if (dx < 0 && dy < 0) {
            return (absDy <= absDx) ? 5 : 6;
        } else {
            return (absDy <= absDx) ? 8 : 7;
        }
    }

    private static void drawOctant1(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int d = 2 * dy - dx;
        int y = y1;

        for (int x = x1; x <= x2; x++) {
            setPixel(image, x, y, color);
            if (d > 0) {
                y++;
                d += 2 * (dy - dx);
            } else {
                d += 2 * dy;
            }
        }
    }

    private static void drawOctant2(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int d = 2 * dx - dy;
        int x = x1;

        for (int y = y1; y <= y2; y++) {
            setPixel(image, x, y, color);
            if (d > 0) {
                x++;
                d += 2 * (dx - dy);
            } else {
                d += 2 * dx;
            }
        }
    }

    private static void drawOctant3(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x1 - x2;
        int dy = y2 - y1;
        int d = 2 * dx - dy;
        int x = x1;

        for (int y = y1; y <= y2; y++) {
            setPixel(image, x, y, color);
            if (d > 0) {
                x--;
                d += 2 * (dx - dy);
            } else {
                d += 2 * dx;
            }
        }
    }

    private static void drawOctant4(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x1 - x2;
        int dy = y2 - y1;
        int d = 2 * dy - dx;
        int y = y1;

        for (int x = x1; x >= x2; x--) {
            setPixel(image, x, y, color);
            if (d > 0) {
                y++;
                d += 2 * (dy - dx);
            } else {
                d += 2 * dy;
            }
        }
    }

    private static void drawOctant5(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        int d = 2 * dy - dx;
        int y = y1;

        for (int x = x1; x >= x2; x--) {
            setPixel(image, x, y, color);
            if (d > 0) {
                y--;
                d += 2 * (dy - dx);
            } else {
                d += 2 * dy;
            }
        }
    }

    private static void drawOctant6(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        int d = 2 * dx - dy;
        int x = x1;

        for (int y = y1; y >= y2; y--) {
            setPixel(image, x, y, color);
            if (d > 0) {
                x--;
                d += 2 * (dx - dy);
            } else {
                d += 2 * dx;
            }
        }
    }

    private static void drawOctant7(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x2 - x1;
        int dy = y1 - y2;
        int d = 2 * dx - dy;
        int x = x1;

        for (int y = y1; y >= y2; y--) {
            setPixel(image, x, y, color);
            if (d > 0) {
                x++;
                d += 2 * (dx - dy);
            } else {
                d += 2 * dx;
            }
        }
    }

    private static void drawOctant8(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        int dx = x2 - x1;
        int dy = y1 - y2;
        int d = 2 * dy - dx;
        int y = y1;

        for (int x = x1; x <= x2; x++) {
            setPixel(image, x, y, color);
            if (d > 0) {
                y--;
                d += 2 * (dy - dx);
            } else {
                d += 2 * dy;
            }
        }
    }

    private static void setPixel(BufferedImage image, int x, int y, Color color) {
        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) return;
        image.setRGB(x, y, color.getRGB());
    }
}