package ru.nsu.fit.g23210.lunkova.ui.dialog;

import javax.swing.*;
import java.awt.*;

public class AboutDialog extends JDialog {
    public AboutDialog(Frame owner) {
        super(owner, "О программе", true);
        setLayout(new BorderLayout());

        JLabel info = new JLabel(
                "<html><center>" +
                        "<h2>ICG Wireframe</h2>" +
                        "<p><b>Задача 4:</b> фигура вращения с образующей,<br>" +
                        "построенной по опорным точкам с помощью B-сплайна</p>" +
                        "<p>Программа позволяет редактировать образующую,<br>" +
                        "строить проволочную 3D-модель вращения<br>" +
                        "и отображать её в перспективной проекции.</p>" +
                        "<p><b>Автор:</b> Лунькова Екатерина<br>" +
                        "<b>Группа:</b> 23210<br>" +
                        "</center></html>",
                SwingConstants.CENTER
        );

        info.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        add(info, BorderLayout.CENTER);

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okButton);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
        setResizable(false);
    }
}