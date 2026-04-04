package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import ru.nsu.fit.g23210.lunkova.Filter.WatercolorFilter;
import javax.swing.*;
import java.awt.*;

public class WatercolorDialog extends JDialog {

    private JSlider brushSizeSlider;
    private JSpinner brushSizeSpinner;
    private JSlider intensitySlider;
    private JSpinner intensitySpinner;
    private JButton okButton;
    private JButton cancelButton;

    private int selectedMedianRadius;
    private float selectedSharpeningStrength;
    private boolean confirmed = false;

    // Флаги для предотвращения зацикливания событий
    private boolean isUpdatingIntensityFromSlider = false;
    private boolean isUpdatingIntensityFromSpinner = false;
    private boolean isUpdatingBrushFromSlider = false;
    private boolean isUpdatingBrushFromSpinner = false;

    public WatercolorDialog(JFrame parent, int defaultMedianRadius, float defaultSharpeningStrength) {
        super(parent, "Акварелизация", true);

        this.selectedMedianRadius = Math.min(3, Math.max(1, defaultMedianRadius));
        this.selectedSharpeningStrength = Math.min(2.0f, Math.max(0.5f, defaultSharpeningStrength));

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(
                "<html><h3>Акварелизация</h3>" +
                        "<p>Создает эффект рисунка акварелью.</p>" +
                        "<p>* Размер кисти: 1-3 (1 - маленькая, 3 - большая)<br>" +
                        "* Интенсивность: 0.5-2.0 (сила резкости)</p>" +
                        "</html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(20));


        JPanel brushPanel = new JPanel(new GridBagLayout());
        brushPanel.setBackground(Color.WHITE);
        brushPanel.setBorder(BorderFactory.createTitledBorder("Размер кисти"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        brushPanel.add(new JLabel("Размер (1-3):"), gbc);

        brushSizeSlider = new JSlider(1, 3, selectedMedianRadius);
        brushSizeSlider.setMajorTickSpacing(1);
        brushSizeSlider.setMinorTickSpacing(1);
        brushSizeSlider.setSnapToTicks(true);
        brushSizeSlider.setPaintTicks(true);
        brushSizeSlider.setPaintLabels(true);

        java.util.Hashtable<Integer, JLabel> labelTable = new java.util.Hashtable<>();
        labelTable.put(1, new JLabel("1 (3x3)"));
        labelTable.put(2, new JLabel("2 (5x5)"));
        labelTable.put(3, new JLabel("3 (7x7)"));
        brushSizeSlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        brushPanel.add(brushSizeSlider, gbc);

        SpinnerNumberModel brushModel = new SpinnerNumberModel(selectedMedianRadius, 1, 3, 1);
        brushSizeSpinner = new JSpinner(brushModel);

        JSpinner.DefaultEditor brushEditor = (JSpinner.DefaultEditor) brushSizeSpinner.getEditor();
        brushEditor.getTextField().setColumns(3);

        gbc.gridx = 2;
        gbc.weightx = 0;
        brushPanel.add(brushSizeSpinner, gbc);

        mainPanel.add(brushPanel);
        mainPanel.add(Box.createVerticalStrut(15));


        JPanel intensityPanel = new JPanel(new GridBagLayout());
        intensityPanel.setBackground(Color.WHITE);
        intensityPanel.setBorder(BorderFactory.createTitledBorder("Интенсивность (резкость)"));

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        intensityPanel.add(new JLabel("Сила резкости (0.5-2.0):"), gbc);

        intensitySlider = new JSlider(5, 20, (int)(selectedSharpeningStrength * 10));
        intensitySlider.setMajorTickSpacing(5);
        intensitySlider.setMinorTickSpacing(1);
        intensitySlider.setPaintTicks(true);
        intensitySlider.setPaintLabels(true);

        labelTable = new java.util.Hashtable<>();
        labelTable.put(5, new JLabel("0.5"));
        labelTable.put(10, new JLabel("1.0"));
        labelTable.put(15, new JLabel("1.5"));
        labelTable.put(20, new JLabel("2.0"));
        intensitySlider.setLabelTable(labelTable);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        intensityPanel.add(intensitySlider, gbc);

        SpinnerNumberModel intensityModel = new SpinnerNumberModel(selectedSharpeningStrength, 0.5, 2.0, 0.1);
        intensitySpinner = new JSpinner(intensityModel);

        JSpinner.DefaultEditor intensityEditor = (JSpinner.DefaultEditor) intensitySpinner.getEditor();
        intensityEditor.getTextField().setColumns(3);

        gbc.gridx = 2;
        gbc.weightx = 0;
        intensityPanel.add(intensitySpinner, gbc);

        mainPanel.add(intensityPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Совет: Для более 'акварельного' эффекта используйте размер кисти 2-3 и интенсивность 1.0.</small></html>"
        );
        noteLabel.setForeground(Color.GRAY);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(noteLabel);

        mainPanel.add(Box.createVerticalStrut(25));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);

        okButton = new JButton("Применить");
        okButton.addActionListener(e -> {
            selectedMedianRadius = (Integer) brushSizeSpinner.getValue();
            selectedSharpeningStrength = ((Double) intensitySpinner.getValue()).floatValue();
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

        mainPanel.add(buttonPanel);

        add(mainPanel, BorderLayout.CENTER);


        brushSizeSlider.addChangeListener(e -> {
            if (!brushSizeSlider.getValueIsAdjusting() && !isUpdatingBrushFromSpinner) {
                isUpdatingBrushFromSlider = true;
                int value = brushSizeSlider.getValue();
                brushSizeSpinner.setValue(value);
                isUpdatingBrushFromSlider = false;
            }
        });


        brushSizeSpinner.addChangeListener(e -> {
            if (!isUpdatingBrushFromSlider) {
                isUpdatingBrushFromSpinner = true;
                int value = (Integer) brushSizeSpinner.getValue();
                brushSizeSlider.setValue(value);
                isUpdatingBrushFromSpinner = false;
            }
        });

        intensitySlider.addChangeListener(e -> {
            if (!intensitySlider.getValueIsAdjusting() && !isUpdatingIntensityFromSpinner) {
                isUpdatingIntensityFromSlider = true;
                float value = intensitySlider.getValue() / 10.0f;
                intensitySpinner.setValue((double) value);
                isUpdatingIntensityFromSlider = false;
            }
        });


        intensitySpinner.addChangeListener(e -> {
            if (!isUpdatingIntensityFromSlider) {
                isUpdatingIntensityFromSpinner = true;
                double value = (Double) intensitySpinner.getValue();
                intensitySlider.setValue((int)(value * 10));
                isUpdatingIntensityFromSpinner = false;
            }
        });

        setSize(500, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Некорректное значение",
                JOptionPane.WARNING_MESSAGE);
    }

    public int getSelectedMedianRadius() {
        return selectedMedianRadius;
    }

    public float getSelectedSharpeningStrength() {
        return selectedSharpeningStrength;
    }

    @Deprecated
    public int getSelectedBrushSize() {
        return selectedMedianRadius;
    }

    @Deprecated
    public float getSelectedIntensity() {
        return selectedSharpeningStrength;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}