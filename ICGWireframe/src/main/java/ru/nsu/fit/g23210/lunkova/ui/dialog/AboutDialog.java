package ru.nsu.fit.g23210.lunkova.ui.dialog;

import javax.swing.*;
import java.awt.*;

public class AboutDialog extends JDialog {
    public AboutDialog(Frame owner) {
        super(owner, "О программе", true);
        setLayout(new BorderLayout());

        JLabel info = new JLabel(
                "<html><center><b>ICG Wireframe</b><br>" +
                        "Задача 4 – Фигура вращения с B-сплайном<br>" +
                        "Автор: студент ФИО<br>" +
                        "Группа: XX-XX<br>" +
                        "2026</center></html>",
                SwingConstants.CENTER
        );
        info.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        add(info, BorderLayout.CENTER);

        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dispose());
        JPanel panel = new JPanel();
        panel.add(ok);
        add(panel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }
}
