package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class RotationDialog extends JDialog {

    private JSlider angleSlider;
    private JSpinner angleSpinner;
    private JButton okButton;
    private JButton cancelButton;

    private double angleValue = 0;
    private boolean confirmed = false;


    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public RotationDialog(JFrame parent, double defaultValue) {
        super(parent, "Поворот изображения", true);

        this.angleValue = defaultValue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Поворот изображения</h3>" +
                        "<p>Поворачивает изображение относительно центра.</p>" +
                        "<p>* Положительные значения — поворот по часовой стрелке<br>" +
                        "* Отрицательные значения — поворот против часовой стрелки</p>" +
                        "<p>Диапазон: от -180° до +180°</p></html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));


        JPanel anglePanel = new JPanel(new GridBagLayout());
        anglePanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        anglePanel.add(new JLabel("Угол поворота (-180° до 180°):"), gbc);


        angleSlider = new JSlider(-180, 180, (int)defaultValue);
        angleSlider.setMajorTickSpacing(45);
        angleSlider.setMinorTickSpacing(15);
        angleSlider.setPaintTicks(true);
        angleSlider.setPaintLabels(true);

        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(-180, new JLabel("-180°"));
        labelTable.put(-90, new JLabel("-90°"));
        labelTable.put(0, new JLabel("0°"));
        labelTable.put(90, new JLabel("90°"));
        labelTable.put(180, new JLabel("180°"));
        angleSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        anglePanel.add(angleSlider, gbc);


        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultValue, -180, 180, 1);
        angleSpinner = new JSpinner(spinnerModel);

        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) angleSpinner.getEditor();
        editor.getTextField().setColumns(5);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        anglePanel.add(angleSpinner, gbc);

        gbc.gridx = 3;
        anglePanel.add(new JLabel("°"), gbc);

        mainPanel.add(anglePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: Поворот выполняется относительно центра изображения.<br>" +
                        "Пустые области заполняются белым цветом.</small></html>"
        );
        noteLabel.setForeground(Color.GRAY);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(noteLabel);

        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);

        okButton = new JButton("Применить");
        okButton.addActionListener(e -> {
            if (validateAndApply()) {
                confirmed = true;
                dispose();
            }
        });

        cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel);

        add(mainPanel, BorderLayout.CENTER);

        // Слушатель для слайдера
        angleSlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !angleSlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                int value = angleSlider.getValue();
                angleSpinner.setValue((double) value);
                updatingFromSlider = false;
            }
        });

        // Слушатель для спиннера
        angleSpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    double value = (Double) angleSpinner.getValue();
                    if (value >= -180 && value <= 180) {
                        angleSlider.setValue((int) value);
                    } else {
                        angleSlider.setValue((int) angleValue);
                        angleSpinner.setValue(angleValue);
                        showWarning("Угол поворота должен быть в диапазоне от -180 до 180!");
                    }
                } catch (Exception ex) {
                    angleSpinner.setValue(angleValue);
                    showWarning("Пожалуйста, введите числовое значение от -180 до 180");
                }
                updatingFromSpinner = false;
            }
        });
setPreferredSize(new Dimension(600, 600));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private boolean validateAndApply() {
        double value;

        try {
            String valueText = ((JSpinner.DefaultEditor) angleSpinner.getEditor()).getTextField().getText();
            value = Double.parseDouble(valueText);
        } catch (NumberFormatException ex) {
            showWarning("Пожалуйста, введите числовое значение угла от -180 до 180");
            return false;
        }

        if (value < -180 || value > 180) {
            showWarning("Угол поворота должен быть в диапазоне от -180 до 180!\nПожалуйста, введите значение от -180 до 180.");
            return false;
        }

        angleValue = value;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public double getAngleValue() {
        return angleValue;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}