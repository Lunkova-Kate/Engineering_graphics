package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import ru.nsu.fit.g23210.lunkova.Filter.GlassFilter;
import javax.swing.*;
import java.awt.*;

public class GlassDialog extends JDialog {

    private JSlider blockSizeSlider;
    private JSpinner blockSizeSpinner;
    private JSlider intensitySlider;
    private JSpinner intensitySpinner;
    private JButton okButton;
    private JButton cancelButton;

    private int selectedBlockSize;
    private float selectedIntensity;
    private boolean confirmed = false;

    private boolean updatingBlockSizeSlider = false;
    private boolean updatingBlockSizeSpinner = false;
    private boolean updatingIntensitySlider = false;
    private boolean updatingIntensitySpinner = false;

    public GlassDialog(JFrame parent, int defaultBlockSize, float defaultIntensity) {
        super(parent, "Эффект стекла (Разбитое стекло)", true);

        this.selectedBlockSize = defaultBlockSize;
        this.selectedIntensity = defaultIntensity;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Эффект разбитого стекла</h3>" +
                        "<p>Создает эффект трещин и искажений, случайно смещая пиксели.</p>" +
                        "<p>• Размер: влияет на величину смещения пикселей (3-50)<br>" +
                        "• Интенсивность: усиливает эффект разбитости (0.5-2.0)</p>" +
                        "</html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Панель для размера
        JPanel blockPanel = new JPanel(new GridBagLayout());
        blockPanel.setBackground(Color.WHITE);
        blockPanel.setBorder(BorderFactory.createTitledBorder("Размер смещения"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        blockPanel.add(new JLabel("Размер (3-50):"), gbc);

        // Слайдер для размера
        blockSizeSlider = new JSlider(3, 50, defaultBlockSize);
        blockSizeSlider.setMajorTickSpacing(10);
        blockSizeSlider.setMinorTickSpacing(5);
        blockSizeSlider.setPaintTicks(true);
        blockSizeSlider.setPaintLabels(true);

        // Настройка меток для слайдера размера
        java.util.Hashtable<Integer, JLabel> blockLabelTable = new java.util.Hashtable<>();
        blockLabelTable.put(3, new JLabel("3"));
        blockLabelTable.put(10, new JLabel("10"));
        blockLabelTable.put(20, new JLabel("20"));
        blockLabelTable.put(30, new JLabel("30"));
        blockLabelTable.put(40, new JLabel("40"));
        blockLabelTable.put(50, new JLabel("50"));
        blockSizeSlider.setLabelTable(blockLabelTable);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        blockPanel.add(blockSizeSlider, gbc);

        // Спиннер для размера
        SpinnerNumberModel blockModel = new SpinnerNumberModel(defaultBlockSize, 3, 50, 1);
        blockSizeSpinner = new JSpinner(blockModel);

        JSpinner.DefaultEditor blockEditor = (JSpinner.DefaultEditor) blockSizeSpinner.getEditor();
        blockEditor.getTextField().setColumns(5);

        // Валидатор для спиннера размера
        blockEditor.getTextField().setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                JTextField textField = (JTextField) input;
                try {
                    int value = Integer.parseInt(textField.getText());
                    return value >= 3 && value <= 50;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            @Override
            public boolean shouldYieldFocus(JComponent input) {
                boolean valid = verify(input);
                if (!valid) {
                    showWarning("Пожалуйста, введите значение от 3 до 50");
                    ((JTextField) input).setText(String.valueOf(selectedBlockSize));
                }
                return valid;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        blockPanel.add(blockSizeSpinner, gbc);

        // Добавляем информацию о размере
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel blockInfoLabel = new JLabel(
                "<html><small>• 3-10: легкое искажение<br>" +
                        "• 15-25: средний эффект<br>" +
                        "• 30-50: сильное разбиение</small></html>"
        );
        blockInfoLabel.setForeground(Color.GRAY);
        blockPanel.add(blockInfoLabel, gbc);

        mainPanel.add(blockPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // Панель для интенсивности
        JPanel intensityPanel = new JPanel(new GridBagLayout());
        intensityPanel.setBackground(Color.WHITE);
        intensityPanel.setBorder(BorderFactory.createTitledBorder("Интенсивность"));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        intensityPanel.add(new JLabel("Сила эффекта (0.5-2.0):"), gbc);

        // Слайдер для интенсивности
        int intensitySliderValue = (int) (defaultIntensity * 10);
        intensitySlider = new JSlider(5, 20, intensitySliderValue);
        intensitySlider.setMajorTickSpacing(3);
        intensitySlider.setMinorTickSpacing(1);
        intensitySlider.setPaintTicks(true);
        intensitySlider.setPaintLabels(true);

        // Настройка меток для слайдера интенсивности
        java.util.Hashtable<Integer, JLabel> intensityLabelTable = new java.util.Hashtable<>();
        intensityLabelTable.put(5, new JLabel("0.5"));
        intensityLabelTable.put(8, new JLabel("0.8"));
        intensityLabelTable.put(10, new JLabel("1.0"));
        intensityLabelTable.put(12, new JLabel("1.2"));
        intensityLabelTable.put(15, new JLabel("1.5"));
        intensityLabelTable.put(18, new JLabel("1.8"));
        intensityLabelTable.put(20, new JLabel("2.0"));
        intensitySlider.setLabelTable(intensityLabelTable);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        intensityPanel.add(intensitySlider, gbc);

        // Спиннер для интенсивности
        SpinnerNumberModel intensityModel = new SpinnerNumberModel(defaultIntensity, 0.5, 2.0, 0.1);
        intensitySpinner = new JSpinner(intensityModel);

        JSpinner.NumberEditor intensityEditor = new JSpinner.NumberEditor(intensitySpinner, "0.0");
        intensitySpinner.setEditor(intensityEditor);

        JFormattedTextField intensityTextField = intensityEditor.getTextField();
        intensityTextField.setColumns(5);

        // Валидатор для спиннера интенсивности
        intensityTextField.setInputVerifier(new InputVerifier() {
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
                    ((JFormattedTextField) input).setValue(selectedIntensity);
                }
                return valid;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        intensityPanel.add(intensitySpinner, gbc);

        // Добавляем информацию об интенсивности
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel intensityInfoLabel = new JLabel(
                "<html><small>• 0.5-0.8: легкий эффект<br>" +
                        "• 1.0: стандартный эффект<br>" +
                        "• 1.2-2.0: сильный эффект разбитости</small></html>"
        );
        intensityInfoLabel.setForeground(Color.GRAY);
        intensityPanel.add(intensityInfoLabel, gbc);

        mainPanel.add(intensityPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Пояснение
        JLabel noteLabel = new JLabel(
                "<html><small>Совет: Комбинация большого размера (30-50) и высокой интенсивности (1.5-2.0)<br>" +
                        "создает эффект сильного повреждения стекла. Малые значения дают легкое искажение.</small></html>"
        );
        noteLabel.setForeground(Color.GRAY);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(noteLabel);

        mainPanel.add(Box.createVerticalStrut(20));

        // Кнопки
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

        // Слушатели для размера
        blockSizeSlider.addChangeListener(e -> {
            if (!updatingBlockSizeSpinner && !blockSizeSlider.getValueIsAdjusting()) {
                updatingBlockSizeSlider = true;
                int value = blockSizeSlider.getValue();
                blockSizeSpinner.setValue(value);
                updatingBlockSizeSlider = false;
            }
        });

        blockSizeSpinner.addChangeListener(e -> {
            if (!updatingBlockSizeSlider) {
                updatingBlockSizeSpinner = true;
                try {
                    int value = (Integer) blockSizeSpinner.getValue();
                    if (value >= 3 && value <= 50) {
                        blockSizeSlider.setValue(value);
                        selectedBlockSize = value;
                    } else {
                        blockSizeSpinner.setValue(selectedBlockSize);
                        showWarning("Размер должен быть в диапазоне от 3 до 50!");
                    }
                } catch (Exception ex) {
                    blockSizeSpinner.setValue(selectedBlockSize);
                    showWarning("Пожалуйста, введите целое число от 3 до 50");
                }
                updatingBlockSizeSpinner = false;
            }
        });

        // Слушатели для интенсивности
        intensitySlider.addChangeListener(e -> {
            if (!updatingIntensitySpinner && !intensitySlider.getValueIsAdjusting()) {
                updatingIntensitySlider = true;
                float value = intensitySlider.getValue() / 10.0f;
                intensitySpinner.setValue((double) value);
                updatingIntensitySlider = false;
            }
        });

        intensitySpinner.addChangeListener(e -> {
            if (!updatingIntensitySlider) {
                updatingIntensitySpinner = true;
                try {
                    Object value = intensitySpinner.getValue();
                    double doubleValue = 0.0;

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
                        intensitySlider.setValue((int) Math.round(doubleValue * 10));
                        selectedIntensity = (float) doubleValue;
                    } else {
                        intensitySpinner.setValue((double) selectedIntensity);
                        showWarning("Интенсивность должна быть в диапазоне от 0.5 до 2.0!");
                    }
                } catch (Exception ex) {
                    intensitySpinner.setValue((double) selectedIntensity);
                    showWarning("Пожалуйста, введите числовое значение от 0.5 до 2.0");
                }
                updatingIntensitySpinner = false;
            }
        });

        setPreferredSize(new Dimension(750, 800));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private boolean validateAndApply() {
        int blockSize;
        float intensity;

        try {
            blockSize = (Integer) blockSizeSpinner.getValue();
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите целое число для размера от 3 до 50");
            return false;
        }

        try {
            Object value = intensitySpinner.getValue();
            if (value instanceof Double) {
                intensity = ((Double) value).floatValue();
            } else if (value instanceof Integer) {
                intensity = ((Integer) value).floatValue();
            } else if (value instanceof Number) {
                intensity = ((Number) value).floatValue();
            } else {
                throw new NumberFormatException();
            }
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите числовое значение интенсивности от 0.5 до 2.0");
            return false;
        }

        if (blockSize < 3 || blockSize > 50) {
            showWarning("Размер должен быть в диапазоне от 3 до 50!");
            return false;
        }

        if (intensity < 0.5 || intensity > 2.0) {
            showWarning("Интенсивность должна быть в диапазоне от 0.5 до 2.0!");
            return false;
        }

        selectedBlockSize = blockSize;
        selectedIntensity = intensity;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public int getSelectedBlockSize() {
        return selectedBlockSize;
    }

    public float getSelectedIntensity() {
        return selectedIntensity;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}