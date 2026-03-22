package ru.nsu.fit.g23210.lunkova.Filter;

import java.awt.image.BufferedImage;

public interface Filter {

    BufferedImage apply(BufferedImage input);

    String getName();
}

