package ru.nsu.fit.g23210.lunkova.ui.dialog;

import ru.nsu.fit.g23210.lunkova.model.builder.Normalizer;
import ru.nsu.fit.g23210.lunkova.model.builder.RevolutionBuilder;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;
import ru.nsu.fit.g23210.lunkova.ui.EditorPanel;
import ru.nsu.fit.g23210.lunkova.ui.RenderPanel;
import ru.nsu.fit.g23210.lunkova.utils.IconLoader;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SplineEditorDialog extends JDialog {
    private final EditorPanel editorPanel;
    private final RenderPanel renderPanel;
    private final JLabel kLabel;
    private final JSpinner nSpinner, mSpinner, m1Spinner;
    private boolean applied = false;

    public SplineEditorDialog(Frame owner,
                              RenderPanel renderPanel,
                              java.util.List<java.awt.geom.Point2D.Double> controlPoints,
                              int n,
                              int m,
                              int m1) {
        super(owner, "Редактор образующей", true);
        this.renderPanel = renderPanel;

        setLayout(new BorderLayout());

        editorPanel = new EditorPanel();
        editorPanel.setSegmentsPerSpline(n);
        add(editorPanel, BorderLayout.CENTER);

        JPanel topToolsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton moveViewBtn = new JButton("Сбросить вид", IconLoader.loadIcon("reset.png"));
        moveViewBtn.setToolTipText("Вернуть центр и стандартный масштаб редактора");
        moveViewBtn.addActionListener(e -> editorPanel.resetView());

        JButton normalizeBtn = new JButton("Нормализовать", IconLoader.loadIcon("normalize.png"));
        normalizeBtn.setToolTipText("Автоматически вписать образующую в окно редактора");
        normalizeBtn.addActionListener(e -> editorPanel.normalizeView());

        JButton zoomInBtn = new JButton("+");
        zoomInBtn.setToolTipText("Увеличить масштаб редактора");
        zoomInBtn.addActionListener(e -> editorPanel.zoomIn());

        JButton zoomOutBtn = new JButton("-");
        zoomOutBtn.setToolTipText("Уменьшить масштаб редактора");
        zoomOutBtn.addActionListener(e -> editorPanel.zoomOut());

        topToolsPanel.add(moveViewBtn);
        topToolsPanel.add(normalizeBtn);
        topToolsPanel.add(zoomInBtn);
        topToolsPanel.add(zoomOutBtn);
        add(topToolsPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel paramsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        kLabel = new JLabel("0");

        paramsPanel.add(new JLabel("K:"));
        paramsPanel.add(kLabel);

        nSpinner = new JSpinner(new SpinnerNumberModel(n, -1, 200, 1));
        mSpinner = new JSpinner(new SpinnerNumberModel(m, -2, 360, 1));
        m1Spinner = new JSpinner(new SpinnerNumberModel(m1, -1, 30, 1));

        paramsPanel.add(new JLabel("N:"));
        paramsPanel.add(nSpinner);
        paramsPanel.add(new JLabel("M:"));
        paramsPanel.add(mSpinner);
        paramsPanel.add(new JLabel("M1:"));
        paramsPanel.add(m1Spinner);

        editorPanel.setOnControlPointsChanged(this::updateKLabel);
        editorPanel.setControlPoints(controlPoints);
        updateKLabel();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addPointBtn = new JButton("Добавить точку", IconLoader.loadIcon("add.png"));
        addPointBtn.addActionListener(e -> {
            editorPanel.addPoint();
            editorPanel.normalizeView();
            editorPanel.repaint();
        });

        JButton resetBtn = new JButton("Сбросить", IconLoader.loadIcon("reset.png"));
        resetBtn.addActionListener(e -> {
            editorPanel.resetToDefault();
            editorPanel.repaint();
        });

        JButton applyBtn = new JButton("Применить", IconLoader.loadIcon("yes.png"));
        applyBtn.addActionListener(e -> applyChanges(false));

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> applyChanges(true));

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
        setMinimumSize(new Dimension(820, 560));
    }

    private void applyChanges(boolean closeOnSuccess) {
        if (!commitSpinnerEdits()) {
            return;
        }

        int kValue = editorPanel.getControlPointCount();
        updateKLabel();

        int nValue = (Integer) nSpinner.getValue();
        int mValue = (Integer) mSpinner.getValue();
        int m1Value = (Integer) m1Spinner.getValue();

        String error = validateParameters(kValue, nValue, mValue, m1Value);
        if (error != null) {
            JOptionPane.showMessageDialog(
                    this,
                    error,
                    "Ошибка параметров",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        editorPanel.setSegmentsPerSpline(nValue);

        ru.nsu.fit.g23210.lunkova.model.builder.BSplineResult splineResult =
                ru.nsu.fit.g23210.lunkova.model.builder.BSplineResult
                        .buildSpline(editorPanel.getControlPoints(), nValue);

        List<Segment3D> segments = RevolutionBuilder.buildRevolution(
                splineResult.splinePoints,
                splineResult.sectionBoundaryIndices,
                mValue,
                m1Value
        );
        segments = Normalizer.normalize(segments);

        renderPanel.setSegments(segments);

        applied = true;
        if (closeOnSuccess) {
            dispose();
        }
    }

    private void updateKLabel() {
        kLabel.setText(String.valueOf(editorPanel.getControlPointCount()));
    }

    private String validateParameters(int k, int n, int m, int m1) {
        if (k < 4) {
            return "K должно быть не меньше 4 (нужно минимум 4 точки для B-сплайна)";
        }
        if (n < 1) {
            return "N должно быть ≥ 1 (число отрезков)";
        }
        if (m < 2) {
            return "M должно быть ≥ 2 (число образующих)";
        }
        if (m1 < 1) {
            return "M1 должно быть ≥ 1 (сегменты по окружности)";
        }
        if (editorPanel.getControlPointCount() < k) {
            return "Количество опорных точек меньше K";
        }
        return null;
    }

    private boolean commitSpinnerEdits() {
        try {
            nSpinner.commitEdit();
            mSpinner.commitEdit();
            m1Spinner.commitEdit();
            return true;
        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Некорректный ввод параметров",
                    "Ошибка параметров",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public boolean isApplied() {
        return applied;
    }

    public java.util.List<java.awt.geom.Point2D.Double> getControlPoints() {
        return editorPanel.getControlPoints();
    }

    public int getN() {
        return (Integer) nSpinner.getValue();
    }

    public int getM() {
        return (Integer) mSpinner.getValue();
    }

    public int getM1() {
        return (Integer) m1Spinner.getValue();
    }
}
