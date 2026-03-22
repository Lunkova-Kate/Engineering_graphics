package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class SmoothingDialog extends JDialog {

    private JSlider sizeSlider;
    private JSpinner sizeSpinner;
    private JButton okButton;
    private JButton cancelButton;

    private int selectedSize = 3;
    private boolean confirmed = false;

    public SmoothingDialog(JFrame parent, int defaultValue) {
        super(parent, "Сглаживающий фильтр", true);

        this.selectedSize = defaultValue;

        setLayout(new BorderLayout());

        JPanel paramsPanel = new JPanel(new GridBagLayout());
        paramsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        paramsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        paramsPanel.add(new JLabel("Размер окна (нечетное число от 3 до 11):"), gbc);

        sizeSlider = new JSlider(3, 11, defaultValue);
        sizeSlider.setMajorTickSpacing(2);
        sizeSlider.setMinorTickSpacing(2);
        sizeSlider.setSnapToTicks(true);
        sizeSlider.setPaintTicks(true);
        sizeSlider.setPaintLabels(true);

        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        for (int i = 3; i <= 11; i += 2) {
            labelTable.put(i, new JLabel(String.valueOf(i) + "x" + String.valueOf(i)));
        }
        sizeSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        paramsPanel.add(sizeSlider, gbc);

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultValue, 1, 20, 1);
        sizeSpinner = new JSpinner(spinnerModel);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        paramsPanel.add(sizeSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel infoLabel = new JLabel(
                "<html><small>" +
                        "• Допустимые значения: 3, 5, 7, 9, 11 (только нечетные числа)<br>" +
                        "• Используется Гауссово сглаживание<br>" +
                        "</small></html>"
        );
        infoLabel.setForeground(Color.GRAY);
        paramsPanel.add(infoLabel, gbc);

        sizeSlider.addChangeListener(e -> {
            if (!sizeSlider.getValueIsAdjusting()) {
                int value = sizeSlider.getValue();
                if (value % 2 == 0) {
                    value = value + 1;
                    sizeSlider.setValue(value);
                }
                sizeSpinner.setValue(value);
                selectedSize = value;
            }
        });


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        okButton = new JButton("Применить");
        okButton.addActionListener(e -> {
            int value;
            try {
                value = Integer.parseInt(((JSpinner.DefaultEditor) sizeSpinner.getEditor()).getTextField().getText());
            } catch (NumberFormatException ex) {
                showWarning("Пожалуйста, введите числовое значение от 3 до 11");
                return;
            }

            if (value < 3 || value > 11) {
                showWarning("Размер окна должен быть от 3 до 11!\nПожалуйста, введите значение от 3 до 11.");
                return;
            }

            if (value % 2 == 0) {
                showWarning("Размер окна должен быть нечетным!\nПожалуйста, введите нечетное число (3, 5, 7, 9 или 11).");
                return;
            }


            selectedSize = value;
            confirmed = true;
            dispose();
        });

        cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        add(paramsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public int getSelectedSize() {
        return selectedSize;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}