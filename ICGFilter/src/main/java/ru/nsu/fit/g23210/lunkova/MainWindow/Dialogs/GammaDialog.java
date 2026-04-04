package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class GammaDialog extends JDialog {

    private JSlider gammaSlider;
    private JSpinner gammaSpinner;
    private JButton okButton;
    private JButton cancelButton;

    private double gammaValue = 1.0;
    private boolean confirmed = false;

    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public GammaDialog(JFrame parent, double defaultValue) {
        super(parent, "Гамма-коррекция", true);

        this.gammaValue = defaultValue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Гамма-коррекция</h3>" +
                        "<p>Изменяет яркость изображения по нелинейному закону:</p>" +
                        "<p style='font-family:monospace'>new = 255 × (old/255)<sup>γ</sup></p>" +
                        "<p>* γ < 1.0 → осветление (темные участки становятся светлее)<br>" +
                        "* γ = 1.0 → без изменений<br>" +
                        "* γ > 1.0 → затемнение (светлые участки становятся темнее)</p>" +
                        "<p>Диапазон: от 0.1 до 10.0</p></html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel gammaPanel = new JPanel(new GridBagLayout());
        gammaPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gammaPanel.add(new JLabel("Значение γ (0.1-10.0):"), gbc);

        // Слайдер (от 1 до 100, где 1 = 0.1, 100 = 10.0)
        int sliderValue = (int) (defaultValue * 10);
        gammaSlider = new JSlider(1, 100, sliderValue);
        gammaSlider.setMajorTickSpacing(10);
        gammaSlider.setMinorTickSpacing(5);
        gammaSlider.setPaintTicks(true);
        gammaSlider.setPaintLabels(true);

        // Настройка меток для слайдера
        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(1, new JLabel("0.1"));
        labelTable.put(10, new JLabel("1.0"));
        labelTable.put(25, new JLabel("2.5"));
        labelTable.put(50, new JLabel("5.0"));
        labelTable.put(75, new JLabel("7.5"));
        labelTable.put(100, new JLabel("10.0"));
        gammaSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gammaPanel.add(gammaSlider, gbc);

        // Спиннер с ограничениями
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultValue, 0.1, 10.0, 0.1);
        gammaSpinner = new JSpinner(spinnerModel);

        // Настраиваем редактор для корректного отображения дробных чисел
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(gammaSpinner, "0.00");
        gammaSpinner.setEditor(editor);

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
                    return value >= 0.1 && value <= 10.0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            @Override
            public boolean shouldYieldFocus(JComponent input) {
                boolean valid = verify(input);
                if (!valid) {
                    showWarning("Пожалуйста, введите значение от 0.1 до 10.0");
                    ((JFormattedTextField) input).setValue(gammaValue);
                }
                return valid;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gammaPanel.add(gammaSpinner, gbc);

        mainPanel.add(gammaPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: γ < 1 осветляет изображение, γ > 1 затемняет.</small></html>"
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
        gammaSlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !gammaSlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                double value = gammaSlider.getValue() / 10.0;
                gammaSpinner.setValue(value);
                updatingFromSlider = false;
            }
        });

        // Слушатель для спиннера
        gammaSpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    Object value = gammaSpinner.getValue();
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

                    if (doubleValue >= 0.1 && doubleValue <= 10.0) {
                        gammaSlider.setValue((int) Math.round(doubleValue * 10));
                        gammaValue = doubleValue;
                    } else {
                        // Возвращаем предыдущее корректное значение
                        gammaSpinner.setValue(gammaValue);
                        showWarning("Значение γ должно быть в диапазоне от 0.1 до 10.0!");
                    }
                } catch (Exception ex) {
                    gammaSpinner.setValue(gammaValue);
                    showWarning("Пожалуйста, введите числовое значение от 0.1 до 10.0");
                }
                updatingFromSpinner = false;
            }
        });

        setPreferredSize(new Dimension(650, 550));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private boolean validateAndApply() {
        double gamma;

        try {
            Object value = gammaSpinner.getValue();
            if (value instanceof Double) {
                gamma = (Double) value;
            } else if (value instanceof Integer) {
                gamma = ((Integer) value).doubleValue();
            } else if (value instanceof Number) {
                gamma = ((Number) value).doubleValue();
            } else {
                throw new NumberFormatException();
            }
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите числовое значение γ от 0.1 до 10.0");
            return false;
        }

        if (gamma < 0.1 || gamma > 10.0) {
            showWarning("Значение γ должно быть в диапазоне от 0.1 до 10.0!");
            return false;
        }

        gammaValue = gamma;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public double getGammaValue() {
        return gammaValue;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}