package ru.nsu.fit.g23210.lunkova.MainWindow.Button;

import javax.swing.*;
import java.awt.*;

public class ToolButton extends JButton {
    public ToolButton(String iconPath, String tooltip, int width, int height) {
        ImageIcon icon = new ImageIcon(iconPath);
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaled));

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setToolTipText(tooltip);
    }
}