package ru.nsu.fit.g23210.lunkova.utils;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class IconLoader {
    public static ImageIcon loadIcon(String name) {
        URL url = IconLoader.class.getClassLoader().getResource(name);
        if (url == null) {
            System.err.println("Иконка не найдена: " + name);
            return null;
        }
        ImageIcon icon = new ImageIcon(url);
        Image img = icon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
