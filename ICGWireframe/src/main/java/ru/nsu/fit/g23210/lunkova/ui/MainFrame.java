package ru.nsu.fit.g23210.lunkova.ui;

import ru.nsu.fit.g23210.lunkova.model.builder.RevolutionBuilder;
import ru.nsu.fit.g23210.lunkova.model.segment.Segment3D;
import ru.nsu.fit.g23210.lunkova.ui.dialog.AboutDialog;
import ru.nsu.fit.g23210.lunkova.ui.dialog.SplineEditorDialog;
import ru.nsu.fit.g23210.lunkova.utils.IconLoader;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {
    private final RenderPanel renderPanel;
    private JToggleButton axesButton;  // кнопка-переключатель для осей
    private JButton lastPressedButton; // отслеживаем последнюю нажатую кнопку
    private java.util.List<java.awt.geom.Point2D.Double> savedControlPoints = new java.util.ArrayList<>();
    private int savedN = 20;
    private int savedM = 24;
    private int savedM1 = 3;
    private JCheckBoxMenuItem axesMenuItem;

    private java.io.File currentSceneFile;


    public MainFrame() {
        setTitle("ICG Wireframe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));

        renderPanel = new RenderPanel();

        savedControlPoints.add(new java.awt.geom.Point2D.Double(-2.0, 0.0));
        savedControlPoints.add(new java.awt.geom.Point2D.Double(-1.0, 1.0));
        savedControlPoints.add(new java.awt.geom.Point2D.Double(0.0, 0.5));
        savedControlPoints.add(new java.awt.geom.Point2D.Double(1.0, 1.5));
        savedControlPoints.add(new java.awt.geom.Point2D.Double(2.0, 0.3));

        add(renderPanel, BorderLayout.CENTER);

        initMenuBar();
        initToolBar();

        // Сразу построить стартовую сцену
        applySceneData(buildSceneData());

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

        axesMenuItem = new JCheckBoxMenuItem("Показать оси");
        axesMenuItem.setState(true);
        axesMenuItem.addActionListener(e -> {
            boolean selected = axesMenuItem.getState();
            if (axesButton != null && axesButton.isSelected() != selected) {
                axesButton.setSelected(selected);
            }
            renderPanel.setShowAxes(selected);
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
        return item;
    }

    private void initToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setRollover(true); // Эффект при наведении


        toolBar.add(makeButton("editor.png", "Редактор образующей", e -> {
            highlightButton((JButton) e.getSource());
            openSplineEditor();
        }));

        toolBar.add(makeButton("reset.png", "Сбросить поворот", e -> {
            highlightButton((JButton) e.getSource());
            resetRotation();
        }));

        axesButton = makeToggleButton("axes.png", "Показать/скрыть оси", e -> {
            boolean selected = axesButton.isSelected();
            if (axesMenuItem != null && axesMenuItem.getState() != selected) {
                axesMenuItem.setState(selected);
            }
            renderPanel.setShowAxes(selected);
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

        if (lastPressedButton != null) {
            lastPressedButton.setBackground(UIManager.getColor("Button.background"));
        }

        button.setBackground(new Color(255, 255, 200)); // Светло-жёлтый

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
        SplineEditorDialog dialog = new SplineEditorDialog(
                this,
                renderPanel,
                savedControlPoints,
                savedN,
                savedM,
                savedM1
        );

        dialog.setVisible(true);

        if (dialog.isApplied()) {
            savedControlPoints = dialog.getControlPoints();
            savedN = dialog.getN();
            savedM = dialog.getM();
            savedM1 = dialog.getM1();

            renderPanel.repaint();
        }
    }
    private ru.nsu.fit.g23210.lunkova.utils.SceneData buildSceneData() {
        ru.nsu.fit.g23210.lunkova.utils.SceneData scene = new ru.nsu.fit.g23210.lunkova.utils.SceneData();
        scene.controlPoints = new java.util.ArrayList<>(savedControlPoints);
        scene.n = savedN;
        scene.m = savedM;
        scene.m1 = savedM1;
        scene.rotationX = renderPanel.getRotationX();
        scene.rotationY = renderPanel.getRotationY();
        scene.rotationZ = renderPanel.getRotationZ();
        scene.zn = renderPanel.getZn();
        return scene;
    }
    private void applySceneData(ru.nsu.fit.g23210.lunkova.utils.SceneData scene) {
        savedControlPoints = new java.util.ArrayList<>(scene.controlPoints);
        savedN = scene.n;
        savedM = scene.m;
        savedM1 = scene.m1;

        renderPanel.setRotation(scene.rotationX, scene.rotationY, scene.rotationZ);
        renderPanel.setZn(scene.zn);

        ru.nsu.fit.g23210.lunkova.model.builder.BSplineResult splineResult =
                ru.nsu.fit.g23210.lunkova.model.builder.BSplineResult
                        .buildSpline(savedControlPoints, savedN);

        java.util.List<Segment3D> segments =
                RevolutionBuilder.buildRevolution(
                        splineResult.splinePoints,
                        splineResult.sectionBoundaryIndices,
                        savedM,
                        savedM1
                );

        segments = ru.nsu.fit.g23210.lunkova.model.builder.Normalizer.normalize(segments);
        renderPanel.setSegments(segments);
    }

    private void saveFile() {
        if (currentSceneFile == null) {
            saveAsFile();
            return;
        }

        try {
            ru.nsu.fit.g23210.lunkova.utils.SceneIO.save(currentSceneFile, buildSceneData());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось сохранить файл:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private void resetRotation() {
        renderPanel.resetRotation();
        JOptionPane.showMessageDialog(this, "Поворот сброшен", "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "ICG scene (*.icg)", "icg"
        ));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                ru.nsu.fit.g23210.lunkova.utils.SceneData scene =
                        ru.nsu.fit.g23210.lunkova.utils.SceneIO.load(file);

                applySceneData(scene);
                currentSceneFile = file;   // ВАЖНО
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Некорректный файл сцены:\n" + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }



    private void saveAsFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "ICG scene (*.icg)", "icg"
        ));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".icg")) {
                file = new File(file.getAbsolutePath() + ".icg");
            }

            currentSceneFile = file;
            saveFile();
        }
    }

    private void openDisplaySettings() {
        String input = JOptionPane.showInputDialog(
                this,
                "Введите zn (zoom):",
                renderPanel.getZn()
        );

        if (input != null) {
            try {
                double zn = Double.parseDouble(input);
                if (zn > 0) {
                    renderPanel.setZn(zn);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Неверное число");
            }
        }
    }
}