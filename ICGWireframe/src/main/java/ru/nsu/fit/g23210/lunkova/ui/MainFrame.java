package ru.nsu.fit.g23210.lunkova.ui;

import ru.nsu.fit.g23210.lunkova.ui.dialog.AboutDialog;
import ru.nsu.fit.g23210.lunkova.ui.dialog.SplineEditorDialog;
import ru.nsu.fit.g23210.lunkova.utils.IconLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private final RenderPanel renderPanel;
    private JToggleButton axesButton;  // кнопка-переключатель для осей
    private JButton lastPressedButton; // отслеживаем последнюю нажатую кнопку

    public MainFrame() {
        setTitle("ICG Wireframe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));

        renderPanel = new RenderPanel();
        add(renderPanel, BorderLayout.CENTER);

        initMenuBar();
        initToolBar();
        initStatusBar();

        pack();
        setLocationRelativeTo(null);
    }

    private void initMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.add(createMenuItem("Открыть...", null, e -> openFile()));
        fileMenu.add(createMenuItem("Сохранить", null, e -> saveFile()));
        fileMenu.add(createMenuItem("Сохранить как...", null, e -> saveAsFile()));
        fileMenu.addSeparator();
        fileMenu.add(createMenuItem("Выход", null, e -> System.exit(0)));

        JMenu editMenu = new JMenu("Правка");
        editMenu.add(createMenuItem("Редактор образующей...", null, e -> openSplineEditor()));
        editMenu.add(createMenuItem("Параметры отображения...", null, e -> openDisplaySettings()));

        JMenu viewMenu = new JMenu("Вид");
        viewMenu.add(createMenuItem("Сбросить поворот", null, e -> resetRotation()));

        JCheckBoxMenuItem axesMenuItem = new JCheckBoxMenuItem("Показать оси");
        axesMenuItem.setState(true);
        axesMenuItem.addActionListener(e -> {
            boolean selected = ((JCheckBoxMenuItem) e.getSource()).getState();
            axesButton.setSelected(selected);
            renderPanel.setShowAxes(selected);
            renderPanel.repaint();
        });
        viewMenu.add(axesMenuItem);

        JMenu helpMenu = new JMenu("Справка");
        helpMenu.add(createMenuItem("О программе", null, e ->
                new AboutDialog(this).setVisible(true)));

        bar.add(fileMenu);
        bar.add(editMenu);
        bar.add(viewMenu);
        bar.add(helpMenu);
        setJMenuBar(bar);
    }

    private JMenuItem createMenuItem(String text, Icon icon, java.awt.event.ActionListener action) {
        JMenuItem item = new JMenuItem(text, icon);
        item.addActionListener(action);
        // Добавляем визуальный эффект при наведении уже есть по умолчанию
        return item;
    }

    private void initToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setRollover(true); // Эффект при наведении

        // Обычные кнопки с эффектом нажатия
        toolBar.add(makeButton("editor.png", "Редактор образующей", e -> {
            highlightButton((JButton) e.getSource());
            openSplineEditor();
        }));

        toolBar.add(makeButton("reset.png", "Сбросить поворот", e -> {
            highlightButton((JButton) e.getSource());
            resetRotation();
        }));

        // Кнопка-переключатель для осей
        axesButton = makeToggleButton("axes.png", "Показать/скрыть оси", e -> {
            boolean selected = ((JToggleButton) e.getSource()).isSelected();
            renderPanel.setShowAxes(selected);
            renderPanel.repaint();
        });
        axesButton.setSelected(true);
        toolBar.add(axesButton);

        toolBar.addSeparator();

        toolBar.add(makeButton("open.png", "Открыть файл", e -> {
            highlightButton((JButton) e.getSource());
            openFile();
        }));

        toolBar.add(makeButton("save.png", "Сохранить файл", e -> {
            highlightButton((JButton) e.getSource());
            saveFile();
        }));

        toolBar.addSeparator();

        toolBar.add(makeButton("about.png", "О программе", e -> {
            highlightButton((JButton) e.getSource());
            new AboutDialog(this).setVisible(true);
        }));

        add(toolBar, BorderLayout.NORTH);
    }

    private void initStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        JLabel status = new JLabel("Готов");
        status.setBorder(BorderFactory.createEtchedBorder());

        JLabel coords = new JLabel("X: 0.0  Y: 0.0  Z: 0.0  Zoom: 1.0x");
        coords.setBorder(BorderFactory.createEtchedBorder());

        statusPanel.add(status, BorderLayout.WEST);
        statusPanel.add(coords, BorderLayout.EAST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JButton makeButton(String iconName, String tooltip, java.awt.event.ActionListener al) {
        ImageIcon icon = IconLoader.loadIcon(iconName);
        JButton btn = new JButton();
        if (icon != null) {
            btn.setIcon(icon);
        } else {
            btn.setText(tooltip.substring(0, 1).toUpperCase());
        }
        btn.setToolTipText(tooltip);
        btn.addActionListener(al);
        btn.setFocusPainted(false);

        // Добавляем эффект нажатия
        btn.addChangeListener(e -> {
            ButtonModel model = btn.getModel();
            if (model.isPressed()) {
                btn.setBackground(UIManager.getColor("Button.select"));
            } else {
                btn.setBackground(UIManager.getColor("Button.background"));
            }
        });

        return btn;
    }

    private JToggleButton makeToggleButton(String iconName, String tooltip,
                                           java.awt.event.ActionListener al) {
        ImageIcon icon = IconLoader.loadIcon(iconName);
        JToggleButton btn = new JToggleButton();
        if (icon != null) {
            btn.setIcon(icon);
        } else {
            btn.setText(tooltip.substring(0, 1).toUpperCase());
        }
        btn.setToolTipText(tooltip);
        btn.addActionListener(al);
        btn.setFocusPainted(false);

        // Добавляем эффект выбранного состояния
        btn.addChangeListener(e -> {
            ButtonModel model = btn.getModel();
            if (model.isSelected()) {
                btn.setBackground(new Color(173, 216, 230)); // Светло-синий
            } else {
                btn.setBackground(UIManager.getColor("Button.background"));
            }
        });

        return btn;
    }

    private void highlightButton(JButton button) {
        // Сбрасываем подсветку с предыдущей кнопки
        if (lastPressedButton != null) {
            lastPressedButton.setBackground(UIManager.getColor("Button.background"));
        }

        // Подсвечиваем текущую
        button.setBackground(new Color(255, 255, 200)); // Светло-жёлтый

        // Запоминаем
        lastPressedButton = button;

        // Через секунду убираем подсветку
        Timer timer = new Timer(500, e -> {
            if (lastPressedButton != null && !lastPressedButton.getModel().isPressed()) {
                lastPressedButton.setBackground(UIManager.getColor("Button.background"));
                lastPressedButton = null;
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void openSplineEditor() {
        SplineEditorDialog dialog = new SplineEditorDialog(this);
        dialog.setVisible(true);
        // После закрытия диалога можно обновить сцену
        if (dialog.isApplied()) {
            renderPanel.updateScene();
        }
    }

    private void resetRotation() {
        renderPanel.resetRotation();
        JOptionPane.showMessageDialog(this, "Поворот сброшен", "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void openFile() {
        JOptionPane.showMessageDialog(this, "Открытие файла (будет реализовано)",
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveFile() {
        JOptionPane.showMessageDialog(this, "Сохранение файла (будет реализовано)",
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveAsFile() {
        JOptionPane.showMessageDialog(this, "Сохранить как... (будет реализовано)",
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openDisplaySettings() {
        JOptionPane.showMessageDialog(this, "Настройки отображения (будет реализовано)",
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }
}