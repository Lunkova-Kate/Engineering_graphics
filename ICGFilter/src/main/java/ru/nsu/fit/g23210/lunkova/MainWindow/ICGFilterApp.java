package ru.nsu.fit.g23210.lunkova.MainWindow;

import ru.nsu.fit.g23210.lunkova.Filter.BlackWhiteFilter;
import ru.nsu.fit.g23210.lunkova.Filter.SmoothFilter;
import ru.nsu.fit.g23210.lunkova.Filter.Filter;
import ru.nsu.fit.g23210.lunkova.Filter.NegativeFilter;
import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolButton;
import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolToggleButton;
import ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs.SmoothingDialog;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ICGFilterApp extends JFrame {
    private BufferedImage originalImage;
    private BufferedImage currentImage;
    private boolean applyToOriginal = true;
    private boolean actualSizeMode = true;

    private int lastSmoothingSize = 3;


    private JLabel imageLabel;
    private JScrollPane scrollPane;
    private JToggleButton viewModeButton;
    private JCheckBoxMenuItem viewModeMenuItem;
    private JCheckBox applyOriginalCheck;

    public ICGFilterApp() {
        setTitle("ICGFilter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));
        setSize(900, 700);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Color.WHITE);

        createMenuBar();
        createTopPanel();
        createToolPanel();
        createImageViewer();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem openItem = new JMenuItem("Открыть");


        openItem.addActionListener(e -> openImage());
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("Сохранить");


        saveItem.addActionListener(e -> saveImage());
        fileMenu.add(saveItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Выход");


        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        JMenu viewMenu = new JMenu("Вид");


        viewModeMenuItem = new JCheckBoxMenuItem("Реальный размер", true);
        viewModeMenuItem.addActionListener(e -> toggleDisplayMode());
        viewMenu.add(viewModeMenuItem);

        menuBar.add(viewMenu);

        JMenu toolsMenu = new JMenu("Инструменты");


        String[] tools = {"Черно-белое", "Негатив", "Сглаживание", "Резкость", "Тиснение"};
        for (String tool : tools) {
            JMenuItem item = new JMenuItem(tool);
            item.addActionListener(e -> {
                if (tool.equals("Негатив")) {
                    applyFilter(new NegativeFilter());

                } else if (tool.equals("Черно-белое")) {
                    applyFilter(new BlackWhiteFilter());
                } else if(tool.equals("Сглаживание")) {
                    applyFilter(new SmoothFilter());
                }
                else {
                    JOptionPane.showMessageDialog(this,
                            "Инструмент \"" + tool + "\" еще не готов",
                            "Информация", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            toolsMenu.add(item);
        }

        menuBar.add(toolsMenu);


        JMenu helpMenu = new JMenu("Справка");


        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);

        applyOriginalCheck = new JCheckBox("Применять к оригиналу", true);
        applyOriginalCheck.setToolTipText(
                "Если включено — каждый фильтр применяется к исходному изображению; " +
                        "если выключено — фильтры накладываются друг на друга"
        );
        applyOriginalCheck.addActionListener(e -> applyToOriginal = applyOriginalCheck.isSelected());
        applyOriginalCheck.setBackground(Color.WHITE);
        topPanel.add(applyOriginalCheck);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createToolPanel() {
        JPanel toolPanel = new JPanel();
        toolPanel.setLayout(new BoxLayout(toolPanel, BoxLayout.Y_AXIS));
        toolPanel.setBackground(new Color(250, 250, 250));
        toolPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));


        toolPanel.add(createSectionLabel("ФАЙЛ"));
        toolPanel.add(Box.createVerticalStrut(5));

        JButton openButton = new ToolButton("src/main/resources/open.png", "Открыть (Ctrl+O)", 32, 32);
        openButton.addActionListener(e -> openImage());
        toolPanel.add(openButton);
        toolPanel.add(Box.createVerticalStrut(3));

        JButton saveButton = new ToolButton("src/main/resources/save.png", "Сохранить (Ctrl+S)", 32, 32);
        saveButton.addActionListener(e -> saveImage());
        toolPanel.add(saveButton);
        toolPanel.add(Box.createVerticalStrut(10));


        toolPanel.add(createSeparator());
        toolPanel.add(Box.createVerticalStrut(10));

        toolPanel.add(createSectionLabel("ВИД"));
        toolPanel.add(Box.createVerticalStrut(5));

        viewModeButton = new ToolToggleButton("src/main/resources/real_size.png", "Реальный размер", 32, 32);
        viewModeButton.addActionListener(e -> toggleDisplayMode());
        toolPanel.add(viewModeButton);
        toolPanel.add(Box.createVerticalStrut(10));

        toolPanel.add(createSeparator());
        toolPanel.add(Box.createVerticalStrut(10));


        toolPanel.add(createSectionLabel("ФИЛЬТРЫ"));
        toolPanel.add(Box.createVerticalStrut(5));


        JButton bwButton = new ToolButton("src/main/resources/blackwhite.png", "Черно-белое", 32, 32);
        bwButton.addActionListener(e -> applyFilter(new BlackWhiteFilter()));
        toolPanel.add(bwButton);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton negative = new ToolButton("src/main/resources/negative.png", "Негатив", 32, 32);
        negative.addActionListener(e -> applyFilter(new NegativeFilter()));
        toolPanel.add(negative);
        toolPanel.add(Box.createVerticalStrut(3));

        JButton smoothButton = new ToolButton("src/main/resources/smooth.png", "Сглаживание", 32, 32);
        smoothButton.addActionListener(e -> applySmoothingFilter());  // Вызываем наш метод
        toolPanel.add(smoothButton);
        toolPanel.add(Box.createVerticalStrut(3));


        // пока что  заглушки
        String[][] basicTools = {
                {"sharp.png", "Резкость"},
                {"emboss.png", "Тиснение"},

        };

        for (String[] tool : basicTools) {
            JButton btn = new ToolButton("src/main/resources/" + tool[0], tool[1], 32, 32);
            btn.addActionListener(e ->
                    JOptionPane.showMessageDialog(this,
                            tool[1] + " в разработке",
                            "Информация",
                            JOptionPane.INFORMATION_MESSAGE)
            );
            toolPanel.add(btn);
            toolPanel.add(Box.createVerticalStrut(3));
        }

        toolPanel.add(Box.createVerticalStrut(10));
        toolPanel.add(createSeparator());
        toolPanel.add(Box.createVerticalStrut(10));


        toolPanel.add(createSectionLabel("ДОПОЛНИТЕЛЬНО"));
        toolPanel.add(Box.createVerticalStrut(5));

        String[][] advancedTools = {
                {"rotate.png", "Поворот"},
                {"gamma.png", "Гамма-коррекция"},
                {"edges.png", "Границы (Робертс/Собель)"},
                {"floyd.png", "Дизеринг Флойда-Стейнберга"},
                {"ordered.png", "Упорядоченный дизеринг"},
                {"watercolor.png", "Акварелизация"},
                {"glass.png", "Эффект стекла"}
        };

        for (String[] tool : advancedTools) {
            JButton btn = new ToolButton("src/main/resources/" + tool[0], tool[1], 32, 32);
            btn.addActionListener(e ->
                    JOptionPane.showMessageDialog(this,
                            tool[1] + " в разработке",
                            "Информация",
                            JOptionPane.INFORMATION_MESSAGE)
            );
            toolPanel.add(btn);
            toolPanel.add(Box.createVerticalStrut(3));
        }

        toolPanel.add(Box.createVerticalGlue());

        JScrollPane toolScrollPane = new JScrollPane(toolPanel);
        toolScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        toolScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        toolScrollPane.setPreferredSize(new Dimension(180, 0));
        toolScrollPane.setBorder(null);

        add(toolScrollPane, BorderLayout.EAST);
    }


    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 15));
        return label;
    }


    private JSeparator createSeparator() {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(Color.LIGHT_GRAY);
        return separator;
    }

    private void createImageViewer() {
        JPanel viewerContainer = new JPanel(new BorderLayout());
        viewerContainer.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        viewerContainer.setBackground(Color.WHITE);


        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imageLabel.setBackground(Color.WHITE);
        imageLabel.setOpaque(true);


        imageLabel.setText("Загрузите изображение");
        imageLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        imageLabel.setForeground(Color.GRAY);

        imageLabel.setBorder(BorderFactory.createDashedBorder(Color.GRAY, 4, 4));

        scrollPane = new JScrollPane(imageLabel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);

        viewerContainer.add(scrollPane, BorderLayout.CENTER);
        add(viewerContainer, BorderLayout.CENTER);
    }


    private void openImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Выберите изображение");

        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Изображения (PNG, JPEG, BMP, GIF)", "png", "jpg", "jpeg", "bmp", "gif"
        );
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            try {
                BufferedImage image = ImageIO.read(selectedFile);

                if (image == null) {
                    JOptionPane.showMessageDialog(this,
                            "Не удалось загрузить изображение. Возможно, файл поврежден или имеет неподдерживаемый формат.",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                originalImage = image;
                currentImage = image;
                updateImageDisplay();

                if (imageLabel.getText() != null) {
                    imageLabel.setText(null);
                }
                setTitle("ICGFilter - " + selectedFile.getName() +
                        " (" + image.getWidth() + "x" + image.getHeight() + ")");

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при чтении файла: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }


    private void saveImage() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Нет изображения для сохранения",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить изображение");

        FileNameExtensionFilter filter = new FileNameExtensionFilter("PNG изображения", "png");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();


            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }

            try {
                ImageIO.write(currentImage, "png", file);
                JOptionPane.showMessageDialog(this,
                        "Изображение успешно сохранено",
                        "Сохранение", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при сохранении: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void applyFilter(Filter filter) {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BufferedImage input = applyToOriginal ? originalImage : currentImage;
        currentImage = filter.apply(input);

        updateImageDisplay();
    }

    private void applySmoothingFilter() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SmoothingDialog dialog = new SmoothingDialog(this, lastSmoothingSize);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            int selectedSize = dialog.getSelectedSize();
            lastSmoothingSize = selectedSize; //для следующего раза!

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {

                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    SmoothFilter smoothFilter = new SmoothFilter(selectedSize);
                    return smoothFilter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        currentImage = result;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
//                        setTitle(getTitle() + " - Сглаживание применено");
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка при применении фильтра: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                        e.printStackTrace();
                    }
                }
            };

            worker.execute();
        }
    }

    private void updateImageDisplay() {
        if (currentImage == null) return;

        if (actualSizeMode) {

            imageLabel.setIcon(new ImageIcon(currentImage));
            imageLabel.setSize(currentImage.getWidth(), currentImage.getHeight());
        } else {

            Dimension viewSize = scrollPane.getViewport().getSize();

            if (viewSize.width > 0 && viewSize.height > 0) {
                int imgWidth = currentImage.getWidth();
                int imgHeight = currentImage.getHeight();

                double widthScale = (double) viewSize.width / imgWidth;
                double heightScale = (double) viewSize.height / imgHeight;
                double scale = Math.min(widthScale, heightScale);

                int newWidth = (int) (imgWidth * scale);
                int newHeight = (int) (imgHeight * scale);

                Image scaledImage = currentImage.getScaledInstance(
                        newWidth, newHeight, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setIcon(new ImageIcon(currentImage));
            }
        }
    }

    private void toggleDisplayMode() {
        actualSizeMode = !actualSizeMode;


        if (viewModeButton != null) {
            viewModeButton.setSelected(actualSizeMode);
            viewModeButton.setToolTipText(actualSizeMode ? "Реальный размер" : "Подогнать под экран");
        }

        if (viewModeMenuItem != null) {
            viewModeMenuItem.setSelected(actualSizeMode);
        }


        updateImageDisplay();
    }


    private void showAboutDialog() {
        String message =
                "ICGFilter\n\n" +
                        "Программа для обработки  изображений\n\n" +
                        "Возможности:\n" +
                        "• Открытие изображений (PNG, JPEG, BMP, GIF)\n" +
                        "• Сохранение в PNG\n" +
                        "• Режимы отображения: реальный размер/подгонка\n" +
                        "• Фильтры обработки изображений\n\n" +
                        "Автор: Лунькова Екатерина\n" +
                        "Группа: 23210\n\n";


        JOptionPane.showMessageDialog(this,
                message,
                "О программе",
                JOptionPane.INFORMATION_MESSAGE);
    }


    @Override
    public void doLayout() {
        super.doLayout();
        if (!actualSizeMode && currentImage != null) {
            updateImageDisplay();
        }
    }


    public static void main(String[] args) {
        try {

            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            //UIManager.setLookAndFeel("com.apple.laf.AquaLookAndFeel");


            UIManager.put("Panel.background", Color.WHITE);
            UIManager.put("Viewport.background", Color.WHITE);
            UIManager.put("OptionPane.background", Color.WHITE);

        } catch (Exception e) {
            e.printStackTrace();
        }


        SwingUtilities.invokeLater(() -> {
            ICGFilterApp app = new ICGFilterApp();
            app.setVisible(true);
        });
    }
}