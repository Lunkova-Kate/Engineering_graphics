package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import javax.swing.*;
import java.awt.*;

public class FloydSteinbergDialog extends JDialog {

    // Поля класса для хранения компонентов
    private JSlider redSlider;
    private JSlider greenSlider;
    private JSlider blueSlider;

    private JSpinner redSpinner;
    private JSpinner greenSpinner;
    private JSpinner blueSpinner;

    private JButton okButton;
    private JButton cancelButton;

    private int redLevels = 2;
    private int greenLevels = 2;
    private int blueLevels = 2;

    private boolean confirmed = false;

    public FloydSteinbergDialog(JFrame parent, int defaultRed, int defaultGreen, int defaultBlue) {
        super(parent, "Дизеринг Флойда-Стейнберга", true);

        this.redLevels = defaultRed;
        this.greenLevels = defaultGreen;
        this.blueLevels = defaultBlue;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);


        mainPanel.add(Box.createVerticalStrut(20));


        mainPanel.add(createChannelPanel("Красный канал (R)", defaultRed, 0));
        mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(createChannelPanel("Зеленый канал (G)", defaultGreen, 1));
        mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(createChannelPanel("Синий канал (B)", defaultBlue, 2));

        mainPanel.add(Box.createVerticalStrut(20));


        JLabel exampleLabel = new JLabel(
                "<html><small>Примеры:<br>" +
                        "* 2 уровня == 8 возможных цветов (черный, красный, зеленый, синий, желтый, пурпурный, голубой, белый)<br>" +
                        "* 3 уровня = 27 возможных цветов (0, 128, 255 для каждого канала)<br>" +
                        "* 4-128 уровней = плавный градиент<br>" +
                        "* Допустимый диапазон: от 2 до 128</small></html>"
        );
        exampleLabel.setForeground(Color.GRAY);
        exampleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(exampleLabel);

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
        mainPanel.add(Box.createVerticalStrut(50));

        add(mainPanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }


    private JPanel createChannelPanel(String title, int defaultValue, int channel) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(title + ":"), gbc);

        JSlider slider = new JSlider(2, 128, defaultValue);
        slider.setMajorTickSpacing(20);
        slider.setMinorTickSpacing(10);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(slider, gbc);


        SpinnerNumberModel model = new SpinnerNumberModel(defaultValue, 1, 200, 1);
        JSpinner spinner = new JSpinner(model);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(spinner, gbc);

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

        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().addActionListener(e -> validateSpinnerValue(spinner, slider));

        final JSlider finalSlider = slider;
        final JSpinner finalSpinner = spinner;

        slider.addChangeListener(e -> {
            if (!finalSlider.getValueIsAdjusting()) {
                int value = finalSlider.getValue();
                finalSpinner.setValue(value);
            }
        });


        return panel;
    }


    private void validateSpinnerValue(JSpinner spinner, JSlider slider) {
        try {
            int value = Integer.parseInt(((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().getText());

            if (value < 2 || value > 128) {
                showWarning("Уровни квантования должны быть от 2 до 128!\nЗначение будет установлено на " +
                        (value < 2 ? 2 : 128));
                value = Math.min(128, Math.max(2, value));
                spinner.setValue(value);
                slider.setValue(value);
            } else {
                slider.setValue(value);
            }
        } catch (NumberFormatException e) {
            showWarning("Пожалуйста, введите числовое значение от 2 до 128");
            spinner.setValue(slider.getValue());
        }
    }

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


    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public int getRedLevels() { return redLevels; }
    public int getGreenLevels() { return greenLevels; }
    public int getBlueLevels() { return blueLevels; }
    public boolean isConfirmed() { return confirmed; }
}