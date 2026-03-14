package ru.nsu.fit.g23210.lunkova.View;

import ru.nsu.fit.g23210.lunkova.Tool.ToolManager; // ругался чтобы

import javax.swing.*;
import java.awt.*;
import java.util.Hashtable;

public class ParametersDialog extends JDialog {
    private ToolManager toolManager;
    private boolean isLineDialog;

    private JSpinner thicknessSpinner;
    private JSpinner radiusSpinner;
    private JSpinner verticesSpinner;
    private JSpinner rotationSpinner;
    private JCheckBox starCheckBox;



    private JSlider radiusSlider;
    private JSlider rotationSlider;

    private boolean confirmed = false;

    public ParametersDialog(Frame owner, ToolManager toolManager, boolean isLineDialog) {
        super(owner, true); //модальность
        this.toolManager = toolManager;
        this.isLineDialog = isLineDialog;

        setTitle(isLineDialog ? "Параметры линии" : "Параметры штампа");
        setLayout(new BorderLayout());

        createUI();

        pack();
        if (isLineDialog) {
            setSize(new Dimension(300, getHeight()));
        }
        setLocationRelativeTo(owner);
    }

    private void createUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        if (isLineDialog) {
            createLinePanel(mainPanel, gbc);
        } else {
            createStampPanel(mainPanel, gbc);
        }

        add(mainPanel, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private void createLinePanel(JPanel panel, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Толщина линии:"), gbc);

        gbc.gridx = 1;
        thicknessSpinner = new JSpinner(new SpinnerNumberModel(
                toolManager.getLineThickness(), null, null, 1));
        panel.add(thicknessSpinner, gbc);
    }

    private void createStampPanel(JPanel panel, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Радиус:"), gbc);

        gbc.gridx = 1;
        radiusSpinner = new JSpinner(new SpinnerNumberModel(
                toolManager.getStampRadius(), null, null, 1));
        panel.add(radiusSpinner, gbc);

        gbc.gridx = 2;
        radiusSlider = new JSlider(1, 200, toolManager.getStampRadius());
        radiusSlider.setPreferredSize(new Dimension(150, 50));
        panel.add(radiusSlider, gbc);


        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Вершин:"), gbc);

        gbc.gridx = 1;
        verticesSpinner = new JSpinner(new SpinnerNumberModel(
                toolManager.getStampVertices(), null, null, 1));
        panel.add(verticesSpinner, gbc);


        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Поворот (градусы):"), gbc);

        gbc.gridx = 1;

        rotationSpinner = new JSpinner(new SpinnerNumberModel(
                toolManager.getStampRotation(), null, null, 5.0));
        panel.add(rotationSpinner, gbc);

        gbc.gridx = 2;
        rotationSlider = new JSlider(0, 360, (int)toolManager.getStampRotation());
        rotationSlider.setPreferredSize(new Dimension(150, 50));


        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(0, new JLabel("0°"));
        labels.put(90, new JLabel("90°"));
        labels.put(180, new JLabel("180°"));
        labels.put(270, new JLabel("270°"));
        labels.put(360, new JLabel("360°"));
        rotationSlider.setLabelTable(labels);
        rotationSlider.setPaintLabels(true);

        panel.add(rotationSlider, gbc);


        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Тип:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        starCheckBox = new JCheckBox("Звезда", toolManager.isStampStar());
        panel.add(starCheckBox, gbc);


        setupBindings();
    }

    private void setupBindings() {
        radiusSpinner.addChangeListener(e ->
                radiusSlider.setValue((Integer) radiusSpinner.getValue()));
        radiusSlider.addChangeListener(e ->
                radiusSpinner.setValue(radiusSlider.getValue()));

        rotationSpinner.addChangeListener(e -> {
            Double value = (Double) rotationSpinner.getValue();
            rotationSlider.setValue(value.intValue());
        });

        rotationSlider.addChangeListener(e -> {
            Integer value = rotationSlider.getValue();
            rotationSpinner.setValue(value.doubleValue());
        });
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            if (validateInput()) {
                saveValues();
                confirmed = true;
                dispose();
            }
        });

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        panel.add(okButton);
        panel.add(cancelButton);

        return panel;
    }

    private boolean validateInput() {
        try {
            if (isLineDialog) {
                int thickness = (Integer) thicknessSpinner.getValue();
                if (thickness < 1 || thickness > 50) {
                    showError("Толщина линии должна быть от 1 до 50");
                    return false;
                }
            } else {
                int radius = (Integer) radiusSpinner.getValue();
                int vertices = (Integer) verticesSpinner.getValue();
                double rotation = (Double) rotationSpinner.getValue();

                if (radius < 5 || radius > 200) {
                    showError("Радиус должен быть от 5 до 200");
                    return false;
                }
                if (vertices < 3 || vertices > 16) {
                    showError("Количество вершин должно быть от 3 до 16");
                    return false;
                }
                if (rotation < 0 || rotation > 360) {
                    showError("Угол поворота должен быть от 0 до 360");
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            showError("Введите корректные числовые значения");
            return false;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }

    private void saveValues() {
        if (isLineDialog) {
            toolManager.setLineThickness((Integer) thicknessSpinner.getValue());
        } else {
            toolManager.setStampParams(
                    (Integer) radiusSpinner.getValue(),
                    (Integer) verticesSpinner.getValue(),
                    (Double) rotationSpinner.getValue(),
                    starCheckBox.isSelected()
            );
        }
    }

}