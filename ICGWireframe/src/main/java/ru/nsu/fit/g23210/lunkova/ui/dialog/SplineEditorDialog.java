package ru.nsu.fit.g23210.lunkova.ui.dialog;

import ru.nsu.fit.g23210.lunkova.ui.EditorPanel;
import ru.nsu.fit.g23210.lunkova.utils.IconLoader;

import javax.swing.*;
import java.awt.*;
import javax.swing.*;
import java.awt.*;

public class SplineEditorDialog extends JDialog {
    private final EditorPanel editorPanel;
    private final JSpinner kSpinner, nSpinner, mSpinner, m1Spinner;
    private boolean applied = false;

    public SplineEditorDialog(Frame owner) {
        super(owner, "Редактор образующей", true);
        setLayout(new BorderLayout());

        editorPanel = new EditorPanel();
        add(editorPanel, BorderLayout.CENTER);

        // Панель управления внизу
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Панель с параметрами
        JPanel paramsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kSpinner = new JSpinner(new SpinnerNumberModel(6, 4, 50, 1));
        nSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 200, 1));
        mSpinner = new JSpinner(new SpinnerNumberModel(24, 2, 360, 1));
        m1Spinner = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));

        paramsPanel.add(new JLabel("K:"));
        paramsPanel.add(kSpinner);
        paramsPanel.add(new JLabel("N:"));
        paramsPanel.add(nSpinner);
        paramsPanel.add(new JLabel("M:"));
        paramsPanel.add(mSpinner);
        paramsPanel.add(new JLabel("M1:"));
        paramsPanel.add(m1Spinner);

        // Панель с кнопками
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addPointBtn = new JButton("Добавить точку", IconLoader.loadIcon("add.png"));
        addPointBtn.addActionListener(e -> {
            editorPanel.addPoint();
            editorPanel.repaint();
        });

        JButton resetBtn = new JButton("Сбросить", IconLoader.loadIcon("reset.png"));
        resetBtn.addActionListener(e -> {
            editorPanel.resetToDefault();
            editorPanel.repaint();
        });

        JButton applyBtn = new JButton("Применить", IconLoader.loadIcon("yes.png"));
        applyBtn.addActionListener(e -> {
            applied = true;
            // Здесь позже будет обновление сцены
        });

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> {
            applied = true;
            dispose();
        });

        JButton cancelBtn = new JButton("Отмена");
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(addPointBtn);
        buttonPanel.add(resetBtn);
        buttonPanel.add(applyBtn);
        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);

        bottomPanel.add(paramsPanel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
        setMinimumSize(new Dimension(700, 500));
    }

    public boolean isApplied() {
        return applied;
    }
}