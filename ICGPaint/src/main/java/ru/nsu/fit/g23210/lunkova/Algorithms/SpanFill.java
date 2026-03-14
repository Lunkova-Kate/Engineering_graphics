package ru.nsu.fit.g23210.lunkova.Algorithms;

import java.awt.image.BufferedImage;
import java.util.Stack;

public class SpanFill {

    private static class Span {
        int y;
        int xLeft;
        int xRight;

        Span(int y, int xLeft, int xRight) {
            this.y = y;
            this.xLeft = xLeft;
            this.xRight = xRight;
        }
    }

    public static void spanFill(BufferedImage image, int seedX, int seedY, int newColor) {
        int width = image.getWidth();
        int height = image.getHeight();

        if (seedX < 0 || seedX >= width || seedY < 0 || seedY >= height) {
            return;
        }

        int oldColor = image.getRGB(seedX, seedY);

        if (oldColor == newColor) {
            return;
        }

        Stack<Span> stack = new Stack<>();
        stack.push(findSpan(image, seedX, seedY, oldColor));

        while (!stack.isEmpty()) {
            Span current = stack.pop();

            for (int x = current.xLeft; x <= current.xRight; x++) {
                image.setRGB(x, current.y, newColor);
            }

            if (current.y - 1 >= 0) {
                checkNeighborLine(image, current.y - 1, current.xLeft, current.xRight,
                        oldColor, stack);
            }

            if (current.y + 1 < height) {
                checkNeighborLine(image, current.y + 1, current.xLeft, current.xRight,
                        oldColor, stack);
            }
        }
    }

    private static Span findSpan(BufferedImage image, int startX, int y, int targetColor) {
        int width = image.getWidth();

        int xLeft = startX;
        while (xLeft > 0 && image.getRGB(xLeft - 1, y) == targetColor) {
            xLeft--;
        }

        int xRight = startX;
        while (xRight < width - 1 && image.getRGB(xRight + 1, y) == targetColor) {
            xRight++;
        }

        return new Span(y, xLeft, xRight);
    }

    private static void checkNeighborLine(BufferedImage image, int y, int xLeft, int xRight,
                                          int targetColor, Stack<Span> stack) {
        int x = xLeft;

        while (x <= xRight) {
            if (x >= 0 && x < image.getWidth() && image.getRGB(x, y) == targetColor) {
                Span newSpan = findSpan(image, x, y, targetColor);
                stack.push(newSpan);
                x = newSpan.xRight + 1;
            } else {
                x++;
            }
        }
    }
}