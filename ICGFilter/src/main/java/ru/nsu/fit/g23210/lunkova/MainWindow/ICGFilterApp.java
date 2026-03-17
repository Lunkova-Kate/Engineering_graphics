package ru.nsu.fit.g23210.lunkova.MainWindow;



import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolButton;
import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolToggleButton;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ICGFilterApp extends JFrame {
    private BufferedImage originalImage; // исходное изображение, всегда неизменное
    private BufferedImage currentImage;  // текущее отображаемое изображение после фильтров
    private boolean applyToOriginal = true; // режим применения фильтров

    private JLabel imageLabel; // JLabel для отображения currentImage


    public ICGFilterApp() {
        // Базовые настройки окна
        setTitle("ICGFilter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));
        setSize(800, 600);
        setLocationRelativeTo(null);
        createMenuBar();
        createTopPanel();

        createToolPanel();
        createImageViewer();
        pack();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem openItem = new JMenuItem("Открыть");
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("Сохранить");
        fileMenu.add(saveItem);
        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);


        JMenu viewMenu = new JMenu("Вид");

        JCheckBoxMenuItem viewModeItem = new JCheckBoxMenuItem("Реальный размер", true);
        viewMenu.add(viewModeItem);

        menuBar.add(viewMenu);

        // Меню Инструменты -- сюда еще добавь
        JMenu toolsMenu = new JMenu("Инструменты");

        String[] tools = {"Черно-белое", "Негатив", "Сглаживание", "Резкость", "Тиснение"};
        for (String tool : tools) {
            JMenuItem item = new JMenuItem(tool);
            toolsMenu.add(item);
        }

        menuBar.add(toolsMenu);

        JMenu helpMenu = new JMenu("Справка");

        JMenuItem aboutItem = new JMenuItem("О программе");
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JCheckBox applyOriginalCheck = new JCheckBox("Применять к оригиналу", true);
        applyOriginalCheck.setToolTipText(
                "Если включено — каждый фильтр применяется к исходному изображению; " +
                        "если выключено — фильтры накладываются друг на друга"
        );
       // applyOriginalCheck.addActionListener(e -> applyToOriginal = applyOriginalCheck.isSelected());
        topPanel.add(applyOriginalCheck);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createToolPanel() {
        JPanel toolPanel = new JPanel();
        toolPanel.setLayout(new BoxLayout(toolPanel, BoxLayout.Y_AXIS));
        toolPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // ---- Первая группа: Open / Save ----
        toolPanel.add(new ToolButton("src/main/resources/open.png", "Открыть", 32, 32));
        toolPanel.add(Box.createVerticalStrut(5));
        toolPanel.add(new ToolButton("src/main/resources/save.png", "Сохранить", 32, 32));
        toolPanel.add(Box.createVerticalStrut(10));

        toolPanel.add(new ToolToggleButton("src/main/resources/real_size.png", "Реальный размер", 32, 32));
        toolPanel.add(Box.createVerticalStrut(10));

        // Не работает разделитель!!
        JSeparator sep1 = new JSeparator(SwingConstants.HORIZONTAL);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        toolPanel.add(sep1);
        toolPanel.add(Box.createVerticalStrut(10));


        String[][] basicTools = {
                {"Ч/Б", "Черно-белое преобразование", "src/main/resources/blackwhite.png"},
                {"Негатив", "Инверсия цветов", "src/main/resources/negative.png"},
                {"Сглаживание", "Сглаживающий фильтр", "src/main/resources/smooth.png"},
                {"Резкость", "Повышение резкости", "src/main/resources/sharp.png"},
                {"Тиснение", "Эффект тиснения", "src/main/resources/emboss.png"}
        };

        for (String[] tool : basicTools) {
            ToolButton btn = new ToolButton(tool[2], tool[1], 32, 32);
          //  btn.addActionListener(e -> applyBasicFilter(tool[0]));
            toolPanel.add(btn);
            toolPanel.add(Box.createVerticalStrut(5));
        }


        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        toolPanel.add(sep2);
        toolPanel.add(Box.createVerticalStrut(10));


        String[][] advancedTools = {
                {"Поворот", "Поворот изображения", "src/main/resources/rotate.png"},
                {"Гамма", "Гамма-коррекция", "src/main/resources/gamma.png"},
                {"Робертс/Собель", "Выделение границ", "src/main/resources/edges.png"},
                {"Флойда", "Дизеринг Флойда-Стейнберга", "src/main/resources/floyd.png"},
                {"Упорядоченный", "Упорядоченный дизеринг", "src/main/resources/ordered.png"},
                {"Акварель", "Акварелизация", "src/main/resources/watercolor.png"},
                {"Стекло", "Эффект стекла", "src/main/resources/glass.png"}

        };

        for (String[] tool : advancedTools) {
            ToolButton btn = new ToolButton(tool[2], tool[1], 32, 32);
          //  btn.addActionListener(e -> openFilterDialog(tool[0]));
            toolPanel.add(btn);
            toolPanel.add(Box.createVerticalStrut(5));
        }


        JScrollPane scrollPane = new JScrollPane(toolPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setPreferredSize(new Dimension(120, 0));

        add(scrollPane, BorderLayout.EAST);
    }



    private void createImageViewer() {
        JPanel viewerContainer = new JPanel(new BorderLayout());
        viewerContainer.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Простая метка для изображения (пока без скроллов)
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imageLabel.setText("Загрузите изображение");
        imageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        imageLabel.setForeground(Color.GRAY);


        imageLabel.setBorder(BorderFactory.createDashedBorder(Color.GRAY, 5, 5));

        viewerContainer.add(imageLabel, BorderLayout.CENTER);
        add(viewerContainer, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new ICGFilterApp().setVisible(true);
        });
    }
}