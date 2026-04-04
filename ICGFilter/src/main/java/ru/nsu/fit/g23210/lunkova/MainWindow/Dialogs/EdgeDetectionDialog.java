package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import ru.nsu.fit.g23210.lunkova.Filter.EdgeDetectionFilter;
import javax.swing.*;
import java.awt.*;

public class EdgeDetectionDialog extends JDialog {

    private JComboBox<EdgeDetectionFilter.Operator> operatorCombo;
    private JSlider thresholdSlider;
    private JSpinner thresholdSpinner;
    private JButton okButton;
    private JButton cancelButton;

    private EdgeDetectionFilter.Operator selectedOperator;
    private int selectedThreshold;
    private boolean confirmed = false;

    // Флаги для предотвращения зацикливания событий
    private boolean updatingFromSlider = false;
    private boolean updatingFromSpinner = false;

    public EdgeDetectionDialog(JFrame parent,
                               EdgeDetectionFilter.Operator defaultOperator,
                               int defaultThreshold) {
        super(parent, "Выделение границ", true);

        this.selectedOperator = defaultOperator;
        this.selectedThreshold = defaultThreshold;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Выделение границ</h3>" +
                        "<p>Находит границы объектов на изображении.</p>" +
                        "<p>• Оператор Робертса: быстрый, чувствительный к шуму<br>" +
                        "• Оператор Собеля: более устойчив к шуму, дает толстые границы</p>" +
                        "<p>Порог бинаризации: 0-255</p></html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel operatorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        operatorPanel.setBackground(Color.WHITE);
        operatorPanel.add(new JLabel("Оператор:"));

        operatorCombo = new JComboBox<>(EdgeDetectionFilter.Operator.values());
        operatorCombo.setSelectedItem(defaultOperator);
        operatorPanel.add(operatorCombo);

        mainPanel.add(operatorPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        JPanel thresholdPanel = new JPanel(new GridBagLayout());
        thresholdPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        thresholdPanel.add(new JLabel("Порог бинаризации (0-255):"), gbc);

        thresholdSlider = new JSlider(0, 255, defaultThreshold);
        thresholdSlider.setMajorTickSpacing(50);
        thresholdSlider.setMinorTickSpacing(25);
        thresholdSlider.setPaintTicks(true);
        thresholdSlider.setPaintLabels(true);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        thresholdPanel.add(thresholdSlider, gbc);

        // Спиннер без ограничений для ручного ввода
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(defaultThreshold, -1000, 1000, 1);
        thresholdSpinner = new JSpinner(spinnerModel);

        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) thresholdSpinner.getEditor();
        editor.getTextField().setColumns(5);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        thresholdPanel.add(thresholdSpinner, gbc);

        mainPanel.add(thresholdPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: Результат всегда черно-белый.<br>" +
                        "Чем выше порог, тем меньше деталей будет видно.</small></html>"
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
        thresholdSlider.addChangeListener(e -> {
            if (!updatingFromSpinner && !thresholdSlider.getValueIsAdjusting()) {
                updatingFromSlider = true;
                int value = thresholdSlider.getValue();
                thresholdSpinner.setValue(value);
                updatingFromSlider = false;
            }
        });

        // Слушатель для спиннера
        thresholdSpinner.addChangeListener(e -> {
            if (!updatingFromSlider) {
                updatingFromSpinner = true;
                try {
                    int value = (Integer) thresholdSpinner.getValue();
                    if (value >= 0 && value <= 255) {
                        thresholdSlider.setValue(value);
                    } else {
                        // Если значение некорректное, возвращаем к предыдущему
                        thresholdSlider.setValue(selectedThreshold);
                        thresholdSpinner.setValue(selectedThreshold);
                        showWarning("Порог должен быть в диапазоне от 0 до 255!");
                    }
                } catch (Exception ex) {
                    // Если значение не число, возвращаем к предыдущему
                    thresholdSpinner.setValue(selectedThreshold);
                    showWarning("Пожалуйста, введите числовое значение от 0 до 255");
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
        int threshold;

        try {
            String thresholdText = ((JSpinner.DefaultEditor) thresholdSpinner.getEditor()).getTextField().getText();
            threshold = Integer.parseInt(thresholdText);
        } catch (NumberFormatException ex) {
            showWarning("Пожалуйста, введите числовое значение от 0 до 255");
            return false;
        }

        if (threshold < 0 || threshold > 255) {
            showWarning("Порог должен быть в диапазоне от 0 до 255!\nПожалуйста, введите значение от 0 до 255.");
            return false;
        }

        selectedOperator = (EdgeDetectionFilter.Operator) operatorCombo.getSelectedItem();
        selectedThreshold = threshold;
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public EdgeDetectionFilter.Operator getSelectedOperator() {
        return selectedOperator;
    }

    public int getSelectedThreshold() {
        return selectedThreshold;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}