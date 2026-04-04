package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class OrderedDitheringDialog extends JDialog {

    private JSlider redSlider;
    private JSlider greenSlider;
    private JSlider blueSlider;

    private JSpinner redSpinner;
    private JSpinner greenSpinner;
    private JSpinner blueSpinner;

    private JLabel matrixSizeLabel;
    private JLabel infoLabel;

    private JButton okButton;
    private JButton cancelButton;

    private int redLevels = 2;
    private int greenLevels = 2;
    private int blueLevels = 2;

    private boolean confirmed = false;

    public OrderedDitheringDialog(JFrame parent, int defaultRed, int defaultGreen, int defaultBlue) {
        super(parent, "Упорядоченный дизеринг", true);

        this.redLevels = defaultRed;
        this.greenLevels = defaultGreen;
        this.blueLevels = defaultBlue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);



        // Панели для каждого канала
        mainPanel.add(createChannelPanel("Красный канал (R)", defaultRed, 0));
        mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(createChannelPanel("Зеленый канал (G)", defaultGreen, 1));
        mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(createChannelPanel("Синий канал (B)", defaultBlue, 2));

        mainPanel.add(Box.createVerticalStrut(20));

        // Информация о размере матрицы
        JPanel matrixPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        matrixPanel.setBackground(Color.WHITE);
        matrixPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Автоматически вычисленный размер матрицы"
        ));

        matrixSizeLabel = new JLabel("Размер матрицы: вычисляется...");
        matrixSizeLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        matrixSizeLabel.setForeground(new Color(0, 100, 200));
        matrixPanel.add(matrixSizeLabel);

        mainPanel.add(matrixPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // Пояснение
        infoLabel = new JLabel(
                "<html><small>" +
                        "• Размер матрицы вычисляется по формуле: <b>размер = 256 / (минимальные уровни - 1)</b><br>" +
                        "• Результат округляется до степени двойки (2, 4, 8, 16, 32)<br>" +
                        "• Чем МЕНЬШЕ уровней, тем БОЛЬШЕ матрица<br>" +
                        "• Чем БОЛЬШЕ уровней, тем МЕНЬШЕ матрица" +
                        "</small></html>"
        );
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(infoLabel);

        mainPanel.add(Box.createVerticalStrut(20));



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

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);


        updateMatrixSizeInfo();
    }


    private JPanel createChannelPanel(String title, int defaultValue, int channel) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Название
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(title + ":"), gbc);

        // Слайдер
        JSlider slider = new JSlider(2, 128, defaultValue);
        slider.setMajorTickSpacing(20);
        slider.setMinorTickSpacing(10);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(slider, gbc);

        // Спиннер (расширенный диапазон для проверки)
        SpinnerNumberModel model = new SpinnerNumberModel(defaultValue, 1, 200, 1);
        JSpinner spinner = new JSpinner(model);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(spinner, gbc);

        // Сохраняем в поля
        if (channel == 0) {
            redSlider = slider;
            redSpinner = spinner;
        } else if (channel == 1) {
            greenSlider = slider;
            greenSpinner = spinner;
        } else {
            blueSlider = slider;
            blueSpinner = spinner;
        }

        // Добавляем обработчик для ручного ввода
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().addActionListener(e -> validateSpinnerValue(spinner, slider));

        // Связываем слайдер и спиннер
        final JSlider finalSlider = slider;
        final JSpinner finalSpinner = spinner;

        slider.addChangeListener(e -> {
            if (!finalSlider.getValueIsAdjusting()) {
                int value = finalSlider.getValue();
                finalSpinner.setValue(value);
                updateMatrixSizeInfo();
            }
        });

        spinner.addChangeListener(e -> {
            int value = (Integer) finalSpinner.getValue();
            // Проверяем диапазон
            if (value < 2 || value > 128) {
                int correctValue = Math.min(128, Math.max(2, value));
                if (correctValue != value) {
                    showWarning("Значение должно быть от 2 до 128!\nБудет установлено: " + correctValue);
                    finalSpinner.setValue(correctValue);
                    return;
                }
            }
            finalSlider.setValue(value);
            updateMatrixSizeInfo();
        });

        return panel;
    }

    /**
     * Проверяет значение спиннера
     */
    private void validateSpinnerValue(JSpinner spinner, JSlider slider) {
        try {
            int value = Integer.parseInt(((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().getText());

            if (value < 2 || value > 128) {
                showWarning("Уровни квантования должны быть от 2 до 128!\nЗначение будет установлено на " +
                        (value < 2 ? 2 : 128));
                value = Math.min(128, Math.max(2, value));
                spinner.setValue(value);
                slider.setValue(value);
                updateMatrixSizeInfo();
            } else {
                slider.setValue(value);
            }
        } catch (NumberFormatException e) {
            showWarning("Пожалуйста, введите числовое значение от 2 до 128");
            spinner.setValue(slider.getValue());
        }
    }

    /**
     * Вычисляет размер матрицы на основе текущих уровней
     */
    private int calculateMatrixSize() {
        int red = (Integer) redSpinner.getValue();
        int green = (Integer) greenSpinner.getValue();
        int blue = (Integer) blueSpinner.getValue();

        int minLevels = Math.min(red, Math.min(green, blue));
        int targetSize = 256 / (minLevels - 1);

        if (targetSize <= 2) return 2;
        if (targetSize <= 4) return 4;
        if (targetSize <= 8) return 8;
        if (targetSize <= 16) return 16;
        return 32;
    }

    /**
     * Обновляет информацию о размере матрицы
     */
    private void updateMatrixSizeInfo() {
        int size = calculateMatrixSize();
        matrixSizeLabel.setText("Размер матрицы: " + size + "x" + size);

        // Добавляем пояснение
        int red = (Integer) redSpinner.getValue();
        int green = (Integer) greenSpinner.getValue();
        int blue = (Integer) blueSpinner.getValue();
        int minLevels = Math.min(red, Math.min(green, blue));


    }

    /**
     * Создает таблицу примеров
     */


    /**
     * Проверяет все значения и применяет их
     */
    private boolean validateAndApply() {
        int red, green, blue;

        try {
            red = Integer.parseInt(((JSpinner.DefaultEditor) redSpinner.getEditor()).getTextField().getText());
            green = Integer.parseInt(((JSpinner.DefaultEditor) greenSpinner.getEditor()).getTextField().getText());
            blue = Integer.parseInt(((JSpinner.DefaultEditor) blueSpinner.getEditor()).getTextField().getText());
        } catch (NumberFormatException e) {
            showWarning("Пожалуйста, введите корректные числовые значения");
            return false;
        }

        if (red < 2 || red > 128 || green < 2 || green > 128 || blue < 2 || blue > 128) {
            showWarning("Все значения должны быть в диапазоне от 2 до 128!\n" +
                    "Красный: " + red + ", Зеленый: " + green + ", Синий: " + blue);
            return false;
        }

        redLevels = red;
        greenLevels = green;
        blueLevels = blue;

        return true;
    }

    /**
     * Показывает предупреждение
     */
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Некорректное значение", JOptionPane.WARNING_MESSAGE);
    }

    public int getRedLevels() { return redLevels; }
    public int getGreenLevels() { return greenLevels; }
    public int getBlueLevels() { return blueLevels; }
    public boolean isConfirmed() { return confirmed; }
}