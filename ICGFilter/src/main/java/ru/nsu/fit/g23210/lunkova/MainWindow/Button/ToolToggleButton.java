package ru.nsu.fit.g23210.lunkova.MainWindow.Button;

import javax.swing.*;
import java.awt.*;

public class ToolToggleButton extends JToggleButton {
    public ToolToggleButton(String iconPath, String tooltip, int width, int height) {
        ImageIcon icon = new ImageIcon(iconPath);
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaled));

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setToolTipText(tooltip);
        setRolloverEnabled(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (isSelected()) {
            g.setColor(new Color(0, 0, 0, 50)); // темнее когда выбрана
            g.fillRect(0, 0, getWidth(), getHeight());
        } else if (getModel().isPressed()) {
            g.setColor(new Color(0, 0, 0, 50));
            g.fillRect(0, 0, getWidth(), getHeight());
        } else if (getModel().isRollover()) {
            g.setColor(new Color(255, 255, 255, 30));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        super.paintComponent(g);
    }
}