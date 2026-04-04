package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class SharpeningDialog extends JDialog {

    private JSlider strengthSlider;
    private JSpinner strengthSpinner;
    private JButton okButton;
    private JButton cancelButton;

    private float strengthValue = 1.0f;
    private boolean confirmed = false;

    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public SharpeningDialog(JFrame parent, float defaultValue) {
        super(parent, "Повышение резкости", true);

        this.strengthValue = defaultValue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Повышение резкости</h3>" +
                        "<p>Усиливает контраст на границах объектов, делая изображение более четким.</p>" +
                        "<p>• Сила 0.5 - слабый эффект<br>" +
                        "• Сила 1.0 - нормальный эффект (по умолчанию)<br>" +
                        "• Сила 2.0 - сильный эффект</p>" +
                        "<p>Диапазон: от 0.5 до 2.0</p></html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel strengthPanel = new JPanel(new GridBagLayout());
        strengthPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        strengthPanel.add(new JLabel("Сила эффекта (0.5-2.0):"), gbc);

        // Слайдер (от 5 до 20, где 5 = 0.5, 20 = 2.0)
        int sliderValue = (int) (defaultValue * 10);
        strengthSlider = new JSlider(5, 20, sliderValue);
        strengthSlider.setMajorTickSpacing(3);
        strengthSlider.setMinorTickSpacing(1);
        strengthSlider.setPaintTicks(true);
        strengthSlider.setPaintLabels(true);

        // Настройка меток для слайдера
        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(5, new JLabel("0.5"));
        labelTable.put(8, new JLabel("0.8"));
        labelTable.put(10, new JLabel("1.0"));
        labelTable.put(12, new JLabel("1.2"));
        labelTable.put(15, new JLabel("1.5"));
        labelTable.put(18, new JLabel("1.8"));
        labelTable.put(20, new JLabel("2.0"));
        strengthSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        strengthPanel.add(strengthSlider, gbc);

        // Спиннер с ограничениями
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultValue, 0.5, 2.0, 0.1);
        strengthSpinner = new JSpinner(spinnerModel);

        // Настраиваем редактор для корректного отображения дробных чисел
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(strengthSpinner, "0.0");
        strengthSpinner.setEditor(editor);

        JFormattedTextField textField = editor.getTextField();
        textField.setColumns(5);

        // Добавляем валидатор для проверки ввода
        textField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                JFormattedTextField ftf = (JFormattedTextField) input;
                try {
                    String text = ftf.getText().replace(',', '.');
                    double value = Double.parseDouble(text);
                    return value >= 0.5 && value <= 2.0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            @Override
            public boolean shouldYieldFocus(JComponent input) {
                boolean valid = verify(input);
                if (!valid) {
                    showWarning("Пожалуйста, введите значение от 0.5 до 2.0");
                    ((JFormattedTextField) input).setValue(strengthValue);
                }
                return valid;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        strengthPanel.add(strengthSpinner, gbc);

        mainPanel.add(strengthPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Добавляем дополнительную информацию о значениях
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel strengthInfoLabel = new JLabel(
                "<html><small>" +
                        "• 0.5-0.8: Легкое повышение резкости<br>" +
                        "• 1.0: Стандартный эффект (рекомендуется)<br>" +
                        "• 1.2-1.5: Заметное повышение резкости<br>" +
                        "• 1.8-2.0: Сильный эффект, возможны артефакты" +
                        "</small></html>"
        );
        strengthInfoLabel.setForeground(Color.GRAY);
        infoPanel.add(strengthInfoLabel, gbc);

        mainPanel.add(infoPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: Слишком сильный эффект может создавать артефакты на краях объектов.</small></html>"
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
        strengthSlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !strengthSlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                float value = strengthSlider.getValue() / 10.0f;
                strengthSpinner.setValue((double) value);
                updatingFromSlider = false;
            }
        });

        // Слушатель для спиннера
        strengthSpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    Object value = strengthSpinner.getValue();
                    double doubleValue = 0.0;

                    // Обрабатываем различные типы чисел
                    if (value instanceof Double) {
                        doubleValue = (Double) value;
                    } else if (value instanceof Integer) {
                        doubleValue = ((Integer) value).doubleValue();
                    } else if (value instanceof Number) {
                        doubleValue = ((Number) value).doubleValue();
                    } else {
                        throw new NumberFormatException();
                    }

                    if (doubleValue >= 0.5 && doubleValue <= 2.0) {
                        strengthSlider.setValue((int) Math.round(doubleValue * 10));
                        strengthValue = (float) doubleValue;
                    } else {
                        // Возвращаем предыдущее корректное значение
                        strengthSpinner.setValue((double) strengthValue);
                        showWarning("Сила эффекта должна быть в диапазоне от 0.5 до 2.0!");
                    }
                } catch (Exception ex) {
                    strengthSpinner.setValue((double) strengthValue);
                    showWarning("Пожалуйста, введите числовое значение от 0.5 до 2.0");
                }
                updatingFromSpinner = false;
            }
        });

        setPreferredSize(new Dimension(700, 650));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private boolean validateAndApply() {
        float strength;

        try {
            Object value = strengthSpinner.getValue();
            if (value instanceof Double) {
                strength = ((Double) value).floatValue();
            } else if (value instanceof Integer) {
                strength = ((Integer) value).floatValue();
            } else if (value instanceof Number) {
                strength = ((Number) value).floatValue();
            } else {
                throw new NumberFormatException();
            }
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите числовое значение силы эффекта от 0.5 до 2.0");
            return false;
        }

        if (strength < 0.5 || strength > 2.0) {
            showWarning("Сила эффекта должна быть в диапазоне от 0.5 до 2.0!");
            return false;
        }

        strengthValue = strength;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public float getStrengthValue() {
        return strengthValue;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}