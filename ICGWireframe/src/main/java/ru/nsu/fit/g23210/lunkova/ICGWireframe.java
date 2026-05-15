package ru.nsu.fit.g23210.lunkova;

import ru.nsu.fit.g23210.lunkova.ui.MainFrame;

import javax.swing.*;

public class ICGWireframe {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
