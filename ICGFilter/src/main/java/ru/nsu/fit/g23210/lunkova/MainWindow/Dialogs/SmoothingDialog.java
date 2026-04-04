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

    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public SmoothingDialog(JFrame parent, int defaultValue) {
        super(parent, "Сглаживающий фильтр", true);

        this.selectedSize = defaultValue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Сглаживающий фильтр</h3>" +
                        "<p>Уменьшает шум и сглаживает резкие переходы на изображении.</p>" +
                        "<p>* Используется Гауссово сглаживание<br>" +
                        "* Больший размер окна = более сильное размытие</p>" +
                        "</html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel sizePanel = new JPanel(new GridBagLayout());
        sizePanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        sizePanel.add(new JLabel("Размер окна (нечетное число от 3 до 11):"), gbc);

        // Слайдер для размера окна (только нечетные значения: 3,5,7,9,11)
        int sliderValue = (defaultValue - 1) / 2; // Преобразуем: 3->1, 5->2, 7->3, 9->4, 11->5
        sizeSlider = new JSlider(1, 5, sliderValue);
        sizeSlider.setMajorTickSpacing(1);
        sizeSlider.setMinorTickSpacing(1);
        sizeSlider.setPaintTicks(true);
        sizeSlider.setPaintLabels(true);
        sizeSlider.setSnapToTicks(true);

        // Настройка меток для слайдера
        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(1, new JLabel("3"));
        labelTable.put(2, new JLabel("5"));
        labelTable.put(3, new JLabel("7"));
        labelTable.put(4, new JLabel("9"));
        labelTable.put(5, new JLabel("11"));
        sizeSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        sizePanel.add(sizeSlider, gbc);

        // Спиннер с ограничениями
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultValue, 3, 11, 1);
        sizeSpinner = new JSpinner(spinnerModel);

        // Настраиваем редактор для ручного ввода
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) sizeSpinner.getEditor();
        editor.getTextField().setColumns(5);

        // Добавляем валидатор для проверки ввода
        editor.getTextField().setInputVerifier(new InputVerifier() {
            @Override
            public boolean verify(JComponent input) {
                JTextField textField = (JTextField) input;
                try {
                    int value = Integer.parseInt(textField.getText());
                    return value >= 3 && value <= 11 && value % 2 != 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            @Override
            public boolean shouldYieldFocus(JComponent input) {
                boolean valid = verify(input);
                if (!valid) {
                    showWarning("Пожалуйста, введите нечетное число от 3 до 11");
                    ((JTextField) input).setText(String.valueOf(selectedSize));
                }
                return valid;
            }
        });

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        sizePanel.add(sizeSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel infoLabel = new JLabel(
                "<html><small>" +
                        "• Допустимые значения: 3, 5, 7, 9, 11 (только нечетные числа)<br>" +
                        "• Больший размер окна дает более сильное размытие<br>" +
                        "• Чем больше размер, тем больше времени требуется на обработку</small></html>"
        );
        infoLabel.setForeground(Color.GRAY);
        sizePanel.add(infoLabel, gbc);

        mainPanel.add(sizePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Рекомендация: для легкого сглаживания используйте размер 3 или 5,<br>" +
                        "для сильного размытия - 9 или 11.</small></html>"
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
        sizeSlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !sizeSlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                int sliderPos = sizeSlider.getValue();
                // Преобразуем позицию слайдера в размер окна: 1->3, 2->5, 3->7, 4->9, 5->11
                int windowSize = sliderPos * 2 + 1;
                sizeSpinner.setValue(windowSize);
                updatingFromSlider = false;
            }
        });

        // Слушатель для спиннера
        sizeSpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    int value = (Integer) sizeSpinner.getValue();

                    if (value >= 3 && value <= 11 && value % 2 != 0) {
                        // Преобразуем размер окна в позицию слайдера: 3->1, 5->2, 7->3, 9->4, 11->5
                        int sliderPos = (value - 1) / 2;
                        sizeSlider.setValue(sliderPos);
                        selectedSize = value;
                    } else {
                        // Если значение нечетное, но в диапазоне - корректируем до ближайшего нечетного
                        if (value >= 3 && value <= 11) {
                            int correctedValue = value % 2 == 0 ? value + 1 : value;
                            if (correctedValue > 11) correctedValue = 11;
                            sizeSpinner.setValue(correctedValue);
                            showWarning("Размер окна должен быть нечетным! Установлено значение: " + correctedValue);
                        } else {
                            // Возвращаем предыдущее корректное значение
                            sizeSpinner.setValue(selectedSize);
                            showWarning("Размер окна должен быть в диапазоне от 3 до 11 и нечетным!");
                        }
                    }
                } catch (Exception ex) {
                    sizeSpinner.setValue(selectedSize);
                    showWarning("Пожалуйста, введите целое число от 3 до 11");
                }
                updatingFromSpinner = false;
            }
        });

        setPreferredSize(new Dimension(700, 550));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private boolean validateAndApply() {
        int size;

        try {
            size = (Integer) sizeSpinner.getValue();
        } catch (Exception ex) {
            showWarning("Пожалуйста, введите целое число от 3 до 11");
            return false;
        }

        // Проверяем, что число в диапазоне
        if (size < 3 || size > 11) {
            showWarning("Размер окна должен быть в диапазоне от 3 до 11!");
            return false;
        }

        // Проверяем, что число нечетное
        if (size % 2 == 0) {
            showWarning("Размер окна должен быть нечетным!\nПожалуйста, выберите нечетное число (3, 5, 7, 9 или 11).");
            return false;
        }

        selectedSize = size;
        return true;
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