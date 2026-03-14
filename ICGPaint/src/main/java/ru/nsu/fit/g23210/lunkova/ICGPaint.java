package ru.nsu.fit.g23210.lunkova;

import ru.nsu.fit.g23210.lunkova.Tool.Tool;
import ru.nsu.fit.g23210.lunkova.Tool.ToolManager;
import ru.nsu.fit.g23210.lunkova.Utils.DrawingPanel;
import ru.nsu.fit.g23210.lunkova.Utils.FileManager;
import ru.nsu.fit.g23210.lunkova.View.ParametersDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

public class ICGPaint extends JFrame {
    private DrawingPanel drawingPanel;
    private ToolManager toolManager;
    private FileManager fileManager;
    private CanvasModel canvasModel; //п


    private JToggleButton lineButton;
    private JToggleButton stampButton;
    private JToggleButton fillButton;
    private ButtonGroup toolGroup;


    private JRadioButtonMenuItem lineMenuItem;
    private JRadioButtonMenuItem stampMenuItem;
    private JRadioButtonMenuItem fillMenuItem;


    private JToggleButton currentColorButton;
    private JPanel currentColorDisplay;

    public ICGPaint() {
        super("ICGPaint");
        setMinimumSize(new Dimension(640, 480));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        BufferedImage initial = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = initial.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, initial.getWidth(), initial.getHeight());
        g.dispose();

        canvasModel = new CanvasModel(initial);

        drawingPanel = new DrawingPanel(canvasModel);
        toolManager = new ToolManager(drawingPanel);
        fileManager = new FileManager(this, canvasModel, drawingPanel);

        setupUI();
        setupCloseHandler();

        pack();
    }

    private void setupCloseHandler() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (fileManager.confirmDiscardChanges()) {
                    dispose();
                }
            }
        });
    }

    private void setupUI() {
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());

        add(createToolBar(), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.add(createColorPanel(), BorderLayout.WEST);

        JScrollPane scrollPane = new JScrollPane(drawingPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);


        toolManager.addColorChangeListener(color -> {
            if (currentColorDisplay != null) {
                currentColorDisplay.setBackground(color);
            }
        });
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem openItem = new JMenuItem("Открыть");
        openItem.addActionListener(e -> openImage());

        JMenuItem saveItem = new JMenuItem("Сохранить");
        saveItem.addActionListener(e -> saveImage());

        JMenuItem saveAsItem = new JMenuItem("Сохранить как...");
        saveAsItem.addActionListener(e -> saveImageAs());

        JMenuItem clearItem = new JMenuItem("Очистить");
        clearItem.addActionListener(e -> drawingPanel.clearCanvas());

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(clearItem);

        JMenu toolMenu = new JMenu("Инструмент");
        ButtonGroup menuToolGroup = new ButtonGroup();

        lineMenuItem = new JRadioButtonMenuItem("Линия", true);
        stampMenuItem = new JRadioButtonMenuItem("Штамп");
        fillMenuItem = new JRadioButtonMenuItem("Заливка");

        menuToolGroup.add(lineMenuItem);
        menuToolGroup.add(stampMenuItem);
        menuToolGroup.add(fillMenuItem);

        lineMenuItem.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.LINE);
            lineButton.setSelected(true);
        });

        stampMenuItem.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.STAMP);
            stampButton.setSelected(true);
        });

        fillMenuItem.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.FILL);
            fillButton.setSelected(true);
        });

        toolMenu.add(lineMenuItem);
        toolMenu.add(stampMenuItem);
        toolMenu.add(fillMenuItem);
        toolMenu.addSeparator();

        JMenuItem lineParamsItem = new JMenuItem("Параметры линии");
        lineParamsItem.addActionListener(e -> showLineParameters());

        JMenuItem stampParamsItem = new JMenuItem("Параметры штампа");
        stampParamsItem.addActionListener(e -> showStampParameters());

        toolMenu.add(lineParamsItem);
        toolMenu.add(stampParamsItem);


        toolMenu.addSeparator();
        JMenuItem customColorMenuItem = new JMenuItem("Выбрать цвет...");
        customColorMenuItem.addActionListener(e -> showCustomColorDialog());
        toolMenu.add(customColorMenuItem);

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(toolMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar("Инструменты");
        toolBar.setFloatable(false);

        toolGroup = new ButtonGroup();

        lineButton = new JToggleButton("Линия");
        lineButton.setToolTipText("Рисование линий");
        lineButton.setSelected(true);
        lineButton.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.LINE);
            lineMenuItem.setSelected(true);
        });
        toolGroup.add(lineButton);
        toolBar.add(lineButton);

        stampButton = new JToggleButton("Штамп");
        stampButton.setToolTipText("Рисование штампов");
        stampButton.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.STAMP);
            stampMenuItem.setSelected(true);
        });
        toolGroup.add(stampButton);
        toolBar.add(stampButton);

        fillButton = new JToggleButton("Заливка");
        fillButton.setToolTipText("Заливка области");
        fillButton.addActionListener(e -> {
            toolManager.setCurrentTool(Tool.FILL);
            fillMenuItem.setSelected(true);
        });
        toolGroup.add(fillButton);
        toolBar.add(fillButton);

        toolBar.addSeparator();

        JButton lineParamsButton = new JButton("Параметры линии");
        lineParamsButton.setToolTipText("Настройка толщины линии");
        lineParamsButton.addActionListener(e -> showLineParameters());
        toolBar.add(lineParamsButton);

        JButton stampParamsButton = new JButton("Параметры штампа");
        stampParamsButton.setToolTipText("Настройка размера, формы и поворота");
        stampParamsButton.addActionListener(e -> showStampParameters());
        toolBar.add(stampParamsButton);

        toolBar.addSeparator();

        JButton clearButton = new JButton("Очистить");
        clearButton.setToolTipText("Очистить рабочую область");
        clearButton.addActionListener(e -> drawingPanel.clearCanvas());
        toolBar.add(clearButton);

        return toolBar;
    }

    private JPanel createColorPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Цвет"));
        panel.setPreferredSize(new Dimension(70, 0));

        Color[] basicColors = {
                Color.BLACK, Color.RED, new Color(255, 255, 0),
                Color.GREEN, new Color(0, 255, 255),
                Color.BLUE, new Color(255, 0, 255),
                Color.WHITE
        };

        ButtonGroup colorGroup = new ButtonGroup();

        for (Color color : basicColors) {
            JToggleButton button = new JToggleButton();
            button.setBackground(color);
            button.setPreferredSize(new Dimension(40, 40));
            button.setMaximumSize(new Dimension(40, 40));
            button.setMinimumSize(new Dimension(40, 40));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setToolTipText(getColorName(color));
            button.setOpaque(true);
            button.setBorderPainted(false);

            if (color == Color.BLACK) {
                button.setSelected(true);
                currentColorButton = button;
                button.setBorderPainted(true);
            }

            button.addActionListener(e -> {
                toolManager.setCurrentColor(color);

                if (currentColorButton != null) {
                    currentColorButton.setSelected(false);
                    currentColorButton.setBorderPainted(false);
                }

                currentColorButton = button;
                currentColorButton.setSelected(true);
                currentColorButton.setBorderPainted(true);
            });

            colorGroup.add(button);
            panel.add(button);
            panel.add(Box.createVerticalStrut(5));
        }

        panel.add(Box.createVerticalStrut(10));

        JButton customColorButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillOval(5, 5, getWidth() - 10, getHeight() - 10);

                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                String dots = "...";
                int x = (getWidth() - fm.stringWidth(dots)) / 2;
                int y = (getHeight() + fm.getAscent() / 2) / 2;
                g2d.drawString(dots, x, y);

                g2d.dispose();
            }
        };

        customColorButton.setPreferredSize(new Dimension(40, 40));
        customColorButton.setMaximumSize(new Dimension(40, 40));
        customColorButton.setMinimumSize(new Dimension(40, 40));
        customColorButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        customColorButton.setToolTipText("Выбрать произвольный цвет");

       customColorButton.setBorderPainted(false);

        customColorButton.addActionListener(e -> showCustomColorDialog());

        panel.add(customColorButton);


        panel.add(Box.createVerticalStrut(10));
        currentColorDisplay = new JPanel();
        currentColorDisplay.setPreferredSize(new Dimension(40, 20));
        currentColorDisplay.setMaximumSize(new Dimension(40, 20));
        currentColorDisplay.setToolTipText("Текущий цвет");
        currentColorDisplay.setBackground(toolManager.getCurrentColor());
        currentColorDisplay.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        panel.add(currentColorDisplay);

        return panel;
    }

    private String getColorName(Color color) {
        if (Color.BLACK.equals(color)) return "Черный";
        if (Color.RED.equals(color)) return "Красный";
        if (Color.GREEN.equals(color)) return "Зеленый";
        if (Color.BLUE.equals(color)) return "Синий";
        if (Color.WHITE.equals(color)) return "Белый";

        if (color.getRed() == 255 && color.getGreen() == 255 && color.getBlue() == 0) return "Желтый";
        if (color.getRed() == 0 && color.getGreen() == 255 && color.getBlue() == 255) return "Голубой";
        if (color.getRed() == 255 && color.getGreen() == 0 && color.getBlue() == 255) return "Пурпурный";

        return "Цвет";
    }

    private void showLineParameters() {
        ParametersDialog dialog = new ParametersDialog(this, toolManager, true);
        dialog.setVisible(true);
    }

    private void showStampParameters() {
        ParametersDialog dialog = new ParametersDialog(this, toolManager, false);
        dialog.setVisible(true);
    }

    private void showCustomColorDialog() {
        Color chosen = JColorChooser.showDialog(this, "Выбор цвета", toolManager.getCurrentColor());
        if (chosen != null) {
            toolManager.setCurrentColor(chosen);

            if (currentColorButton != null) {
                currentColorButton.setSelected(false);
                currentColorButton.setBorderPainted(false);
                currentColorButton = null;
            }
        }
    }

    private void showAboutDialog() {
        String message =
                "ICGPaint\n\n" +
                        "Возможности:\n" +
                        "• Рисование линий (алгоритм Брезенхема)\n" +
                        "• Штампы (многоугольники и звезды 3-16 вершин)\n" +
                        "• Заливка (Span-алгоритм)\n" +
                        "• Сохранение и загрузка изображений\n" +
                        "• Выбор произвольного цвета из палитры\n\n" +
                        "Управление:\n" +
                        "• Клик - рисование/заливка\n" +
                        "• Для линии - два последовательных клика\n" +
                        "• Для штампа - предпросмотр при движении мыши\n" +
                            "Автор: Лунькова Екатерина 23210\n" ;

        JOptionPane.showMessageDialog(this, message, "О программе", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openImage() {
        fileManager.openImage();
        toolManager.resetLine();
    }

    private void saveImage() {
        fileManager.saveImage();
    }

    private void saveImageAs() {
        fileManager.saveImageAs();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ICGPaint().setVisible(true));
    }
}