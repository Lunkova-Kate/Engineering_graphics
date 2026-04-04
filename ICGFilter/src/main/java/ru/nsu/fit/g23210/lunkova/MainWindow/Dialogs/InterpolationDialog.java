package ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs;

import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.ImageScaler;
import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.InterpolationSettings;
import javax.swing.*;
import java.awt.*;

public class InterpolationDialog extends JDialog {

    private JComboBox<ImageScaler.InterpolationType> typeCombo;
    private JButton okButton;
    private JButton cancelButton;

    private ImageScaler.InterpolationType selectedType;
    private boolean confirmed = false;

    public InterpolationDialog(JFrame parent, InterpolationSettings settings) {
        super(parent, "Настройки интерполяции", true);

        this.selectedType = settings.getCurrentType();

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);


        JLabel descriptionLabel = new JLabel(
                "<html><h3>Настройки интерполяции</h3>" +
                        "<p>Интерполяция используется при масштабировании изображения<br>" +
                        "в режиме «подогнать под экран».</p>" +
                        "<p>Разные методы дают разное качество и скорость:</p></html>"
        );
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(descriptionLabel);
        mainPanel.add(Box.createVerticalStrut(15));


        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.setBackground(Color.WHITE);
        selectionPanel.add(new JLabel("Метод интерполяции:"));

        typeCombo = new JComboBox<>(ImageScaler.InterpolationType.values());
        typeCombo.setSelectedItem(settings.getCurrentType());
        selectionPanel.add(typeCombo);

        mainPanel.add(selectionPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel(
                "<html><small>Примечание: Разница заметна при сильном масштабировании.<br>" +
                        "Для фотографий рекомендуется «Билинейная» или «Бикубическая».</small></html>"
        );
        noteLabel.setForeground(Color.GRAY);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(noteLabel);

        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);

        okButton = new JButton("Применить");
        okButton.addActionListener(e -> {
            selectedType = (ImageScaler.InterpolationType) typeCombo.getSelectedItem();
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
    setPreferredSize(new Dimension(600, 500));
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    public ImageScaler.InterpolationType getSelectedType() {
        return selectedType;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}