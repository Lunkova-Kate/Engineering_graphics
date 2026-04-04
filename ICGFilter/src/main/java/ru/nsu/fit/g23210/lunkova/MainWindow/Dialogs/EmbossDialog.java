package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import ru.nsu.fit.g23210.lunkova.Filter.EmbossFilter;
import javax.swing.*;
import java.awt.*;

public class EmbossDialog extends JDialog {

    private JComboBox<EmbossFilter.Direction> directionCombo;
    private JSlider intensitySlider;
    private JSpinner intensitySpinner;
    private JButton okButton;
    private JButton cancelButton;

    private EmbossFilter.Direction selectedDirection;
    private float selectedIntensity;
    private boolean confirmed = false;

    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public EmbossDialog(JFrame parent, EmbossFilter.Direction defaultDirection, float defaultIntensity) {
        super(parent, "Тиснение", true);

        this.selectedDirection = defaultDirection;
        this.selectedIntensity = defaultIntensity;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Фильтр тиснения</h3>" +
                        "<p>Создает эффект рельефа, выделяя границы объектов.</p>" +
                        "<p>* Направление определяет, откуда «падает свет»<br>" +
                        "* Интенсивность влияет на силу эффекта (0.5-2.0)</p>" +
                        "</html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel directionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        directionPanel.setBackground(Color.WHITE);
        directionPanel.add(new JLabel("Направление света:"));

        directionCombo = new JComboBox<>(EmbossFilter.Direction.values());
        directionCombo.setSelectedItem(defaultDirection);
        directionPanel.add(directionCombo);

        mainPanel.add(directionPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        JPanel intensityPanel = new JPanel(new GridBagLayout());
        intensityPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        intensityPanel.add(new JLabel("Интенсивность (0.5-2.0):"), gbc);

        intensitySlider = new JSlider(5, 20, (int)(defaultIntensity * 10));
        intensitySlider.setMajorTickSpacing(5);
        intensitySlider.setMinorTickSpacing(1);
        intensitySlider.setPaintTicks(true);
        intensitySlider.setPaintLabels(true);

        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(5, new JLabel("0.5"));
        labelTable.put(10, new JLabel("1.0"));
        labelTable.put(15, new JLabel("1.5"));
        labelTable.put(20, new JLabel("2.0"));
        intensitySlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        intensityPanel.add(intensitySlider, gbc);

        // Исправленная часть: правильный диапазон и форматтер
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultIntensity, 0.5, 2.0, 0.1);
        intensitySpinner = new JSpinner(spinnerModel);

        // Настраиваем редактор для корректного отображения дробных чисел
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(intensitySpinner, "0.0");
        intensitySpinner.setEditor(editor);

        JFormattedTextField textField = editor.getTextField();
        textField.setColumns(5);

        // Добавляем валидатор для проверки ввода
        textField.setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                JFormattedTextField ftf = (JFormattedTextField) input;
                try {
                    String text = ftf.getText();
                    // Заменяем запятую на точку для корректного парсинга
                    text = text.replace(',', '.');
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

        mainPanel.add(intensityPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: Результат всегда в оттенках серого.<br>" +
                        "Чем выше интенсивность, тем сильнее выражен рельеф.</small></html>"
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
        intensitySlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !intensitySlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                float value = intensitySlider.getValue() / 10.0f;
                intensitySpinner.setValue((double) value);
                updatingFromSlider = false;
            }
        });

        // Исправленный слушатель для спиннера
        intensitySpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    Object value = intensitySpinner.getValue();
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
                        intensitySlider.setValue((int) Math.round(doubleValue * 10));
                        selectedIntensity = (float) doubleValue;
                    } else {
                        // Возвращаем предыдущее корректное значение
                        intensitySpinner.setValue((double) selectedIntensity);
                        showWarning("Интенсивность должна быть в диапазоне от 0.5 до 2.0!");
                    }
                } catch (Exception ex) {
                    intensitySpinner.setValue((double) selectedIntensity);
                    showWarning("Пожалуйста, введите числовое значение от 0.5 до 2.0");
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
        double intensity;

        try {
            // Получаем значение из спиннера
            Object value = intensitySpinner.getValue();
            if (value instanceof Double) {
                intensity = (Double) value;
            } else if (value instanceof Integer) {
                intensity = ((Integer) value).doubleValue();
            } else if (value instanceof Number) {
                intensity = ((Number) value).doubleValue();
            } else {
                throw new NumberFormatException();
            }
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите числовое значение интенсивности от 0.5 до 2.0");
            return false;
        }

        if (intensity < 0.5 || intensity > 2.0) {
            showWarning("Интенсивность должна быть в диапазоне от 0.5 до 2.0!\nПожалуйста, введите значение от 0.5 до 2.0.");
            return false;
        }

        selectedDirection = (EmbossFilter.Direction) directionCombo.getSelectedItem();
        selectedIntensity = (float) intensity;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public EmbossFilter.Direction getSelectedDirection() {
        return selectedDirection;
    }

    public float getSelectedIntensity() {
        return selectedIntensity;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}