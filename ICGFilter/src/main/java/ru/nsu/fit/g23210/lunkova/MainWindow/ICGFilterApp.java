package ru.nsu.fit.g23210.lunkova.MainWindow;

import ru.nsu.fit.g23210.lunkova.Filter.*;
import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolButton;
import ru.nsu.fit.g23210.lunkova.MainWindow.Button.ToolToggleButton;
import ru.nsu.fit.g23210.lunkova.MainWindow.Dialogs.*;
import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.ImageScaler;
import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.InterpolationSettings;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;

import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ICGFilterApp extends JFrame {
    private BufferedImage originalImage;
    private BufferedImage currentImage;


    private BufferedImage processedImage;
    boolean showingOriginal = false;

    private boolean applyToOriginal = true;
    private boolean actualSizeMode = true;

    private int lastSmoothingSize = 3;

    private int lastFloydRed = 2;
    private int lastFloydGreen = 2;
    private int lastFloydBlue = 2;

    private int lastOrderedRed = 2;
    private int lastOrderedGreen = 2;
    private int lastOrderedBlue = 2;

    private double lastGammaValue = 1.0;
    private JLabel imageLabel;
    private JScrollPane scrollPane;
    private JToggleButton viewModeButton;
    private JCheckBoxMenuItem viewModeMenuItem;
    private JCheckBox applyOriginalCheck;

    private InterpolationSettings interpolationSettings;
    private float lastSharpeningStrength = 1.0f;


    private EmbossFilter.Direction lastEmbossDirection = EmbossFilter.Direction.NORTHWEST;
    private float lastEmbossIntensity = 1.0f;

    private EdgeDetectionFilter.Operator lastEdgeOperator = EdgeDetectionFilter.Operator.SOBEL;
    private int lastEdgeThreshold = 30;

    private int lastGlassBlockSize = 10;
    private float lastGlassIntensity = 1.0f;


    private int lastWatercolorBrushSize = 5;
    private float lastWatercolorIntensity = 1.0f;

    private double lastRotationAngle = 0;

    public ICGFilterApp() {
        setTitle("ICGFilter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));
        setSize(900, 700);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Color.WHITE);
        interpolationSettings = new InterpolationSettings();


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
        viewMenu.addSeparator();

        JMenuItem interpolationItem = new JMenuItem("Настройки интерполяции...");
        interpolationItem.addActionListener(e -> openInterpolationSettings());
        viewMenu.add(interpolationItem);


        viewMenu.addSeparator();

        JMenuItem toggleOriginalItem = new JMenuItem("Показать оригинал/результат");
        toggleOriginalItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        toggleOriginalItem.addActionListener(e -> toggleImageDisplay());
        viewMenu.add(toggleOriginalItem);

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
                } else if (tool.equals("Сглаживание")) {
                    applyFilter(new SmoothFilter());
                } else if (tool.equals("Дизеринг Флойда-Стейнберга")) {
                    applyFilter(new FloydSteinbergFilter());
                }
                else if (tool.equals("Упоряжоченный Дизеринг")) {
                    applyFilter(new OrderedDitheringFilter());
                } else if(tool.equals("Гамма-коррекция")) {
                    applyFilter(new GammaFilter());
                }
                else if(tool.equals("Повышение резкости")) {
                    applyFilter(new SharpeningFilter());
                }
                else if (tool.equals("Тиснение")) {
                    applyFilter(new EmbossFilter());
                }
                else if (tool.equals("Эффект стекла")) {
                    applyFilter(new GlassFilter());
                }
                else if (tool.equals("Границы (Робертс/Собель)")) {
                    applyFilter(new EdgeDetectionFilter());
                }
                else if (tool.equals("Акварелизация")) {
                    applyFilter(new WatercolorFilter());
                }
                else if (tool.equals("Поворот")) {
                    applyFilter(new RotationFilter());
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
        smoothButton.addActionListener(e -> applySmoothingFilter());
        toolPanel.add(smoothButton);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton sharpButton = new ToolButton("src/main/resources/sharp.png",
                "Повышение резкости", 32, 32);
        sharpButton.addActionListener(e -> applySharpeningFilter());
        toolPanel.add(sharpButton);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton embossButton = new ToolButton("src/main/resources/emboss.png",
                "Тиснение", 32, 32);
        embossButton.addActionListener(e -> applyEmbossFilter());
        toolPanel.add(embossButton);
        toolPanel.add(Box.createVerticalStrut(3));



        toolPanel.add(Box.createVerticalStrut(10));
        toolPanel.add(createSeparator());
        toolPanel.add(Box.createVerticalStrut(10));


        toolPanel.add(createSectionLabel("ДОПОЛНИТЕЛЬНО"));
        toolPanel.add(Box.createVerticalStrut(5));

        JButton floydButton = new ToolButton("src/main/resources/floyd.png",
                "Дизеринг Флойда-Стейнберга", 32, 32);
        floydButton.addActionListener(e -> applyFloydSteinberg());
        toolPanel.add(floydButton);
        toolPanel.add(Box.createVerticalStrut(3));

        JButton ordered = new ToolButton("src/main/resources/ordered.png", "Упорядоченный Дизеринг" ,32,32);
               ordered.addActionListener(e -> applyOrderedDithering());
        toolPanel.add(ordered);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton gammaButton = new ToolButton("src/main/resources/gamma.png",
                "Гамма-коррекция", 32, 32);
        gammaButton.addActionListener(e -> applyGammaCorrection());
        toolPanel.add(gammaButton);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton edgesButton = new ToolButton("src/main/resources/edges.png",
                "Границы (Робертс/Собель)", 32, 32);
        edgesButton.addActionListener(e -> applyEdgeDetection());
        toolPanel.add(edgesButton);
        toolPanel.add(Box.createVerticalStrut(3));

        JButton glassButton = new ToolButton("src/main/resources/glass.png",
                "Эффект стекла", 32, 32);
        glassButton.addActionListener(e -> applyGlassEffect());
        toolPanel.add(glassButton);
        toolPanel.add(Box.createVerticalStrut(3));


        JButton watercolorButton = new ToolButton("src/main/resources/watercolor.png",
                "Акварелизация", 32, 32);
        watercolorButton.addActionListener(e -> applyWatercolorEffect());
        toolPanel.add(watercolorButton);
        toolPanel.add(Box.createVerticalStrut(3));

        JButton rotateButton = new ToolButton("src/main/resources/rotate.png",
                "Поворот изображения", 32, 32);
        rotateButton.addActionListener(e -> applyRotation());
        toolPanel.add(rotateButton);
        toolPanel.add(Box.createVerticalStrut(3));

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

        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (originalImage != null && processedImage != null) {
                    toggleImageDisplay();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (originalImage != null && processedImage != null) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
            }
        });


        class DragInfo {
            int lastX;
            int lastY;
            boolean dragging = false;
        }
        DragInfo dragInfo = new DragInfo();

        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (originalImage != null) {
                    dragInfo.lastX = e.getX();
                    dragInfo.lastY = e.getY();
                    dragInfo.dragging = true;
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragInfo.dragging = false;
                setCursor(Cursor.getDefaultCursor());
            }
        });

        imageLabel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragInfo.dragging && originalImage != null) {
                    int dx = e.getX() - dragInfo.lastX;
                    int dy = e.getY() - dragInfo.lastY;


                    JViewport viewport = scrollPane.getViewport();
                    Point viewPosition = viewport.getViewPosition();


                    int newX = viewPosition.x - dx;
                    int newY = viewPosition.y - dy;


                    newX = Math.max(0, Math.min(newX, imageLabel.getWidth() - viewport.getWidth()));
                    newY = Math.max(0, Math.min(newY, imageLabel.getHeight() - viewport.getHeight()));

                    viewport.setViewPosition(new Point(newX, newY));

                    dragInfo.lastX = e.getX();
                    dragInfo.lastY = e.getY();
                }
            }
        });

        scrollPane = new JScrollPane(imageLabel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);

        viewerContainer.add(scrollPane, BorderLayout.CENTER);
        add(viewerContainer, BorderLayout.CENTER);
    }


    private void toggleImageDisplay() {
        if (originalImage == null || processedImage == null) return;

        showingOriginal = !showingOriginal;

        if (showingOriginal) {
            currentImage = originalImage;
            setTitle(getTitle().replace(" - результат", "") + " - оригинал");
        } else {
            currentImage = processedImage;
            setTitle(getTitle().replace(" - оригинал", "") + " - результат");
        }

        updateImageDisplay();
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
                processedImage = image;
                showingOriginal = false;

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


    private void openInterpolationSettings() {
        InterpolationDialog dialog = new InterpolationDialog(this, interpolationSettings);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {

            ImageScaler.InterpolationType newType = dialog.getSelectedType();
            interpolationSettings.setCurrentType(newType);

            if (!actualSizeMode && currentImage != null) {
                updateImageDisplay();
            }

            JOptionPane.showMessageDialog(this,
                    "Интерполяция изменена на: " + interpolationSettings.getDisplayName(),
                    "Настройки", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void applyFilter(Filter filter) {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                BufferedImage input = applyToOriginal ? originalImage : currentImage;
                return filter.apply(input);
            }

            @Override
            protected void done() {
                try {
                    BufferedImage result = get();


                    processedImage = result;
                    currentImage = result;
                    showingOriginal = false;

                    updateImageDisplay();

                    setCursor(Cursor.getDefaultCursor());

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
            lastSmoothingSize = selectedSize;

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
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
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

    /**
     * Применение гамма-коррекции с диалогом
     */
    private void applyGammaCorrection() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GammaDialog dialog = new GammaDialog(this, lastGammaValue);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            double gamma = dialog.getGammaValue();
            lastGammaValue = gamma;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    GammaFilter filter = new GammaFilter(gamma);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Применение фильтра повышения резкости с диалогом
     */
    private void applySharpeningFilter() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SharpeningDialog dialog = new SharpeningDialog(this, lastSharpeningStrength);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            float strength = dialog.getStrengthValue();
            lastSharpeningStrength = strength;


            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    SharpeningFilter filter = new SharpeningFilter(strength);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void applyFloydSteinberg() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FloydSteinbergDialog dialog = new FloydSteinbergDialog(
                this, lastFloydRed, lastFloydGreen, lastFloydBlue
        );
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            int redLevels = dialog.getRedLevels();
            int greenLevels = dialog.getGreenLevels();
            int blueLevels = dialog.getBlueLevels();

            lastFloydRed = redLevels;
            lastFloydGreen = greenLevels;
            lastFloydBlue = blueLevels;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    FloydSteinbergFilter filter = new FloydSteinbergFilter(
                            redLevels, greenLevels, blueLevels
                    );
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();

                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;

                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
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

                if (newWidth > 0 && newHeight > 0) {

                    BufferedImage scaledImage = ImageScaler.scale(
                            currentImage, newWidth, newHeight,
                            interpolationSettings.getCurrentType()
                    );
                    imageLabel.setIcon(new ImageIcon(scaledImage));
                } else {
                    imageLabel.setIcon(new ImageIcon(currentImage));
                }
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


    private void applyWatercolorEffect() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        WatercolorDialog dialog = new WatercolorDialog(this, lastWatercolorBrushSize, lastWatercolorIntensity);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            int brushSize = dialog.getSelectedBrushSize();
            float intensity = dialog.getSelectedIntensity();


            lastWatercolorBrushSize = brushSize;
            lastWatercolorIntensity = intensity;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    WatercolorFilter filter = new WatercolorFilter(intensity, brushSize);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void applyGlassEffect() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GlassDialog dialog = new GlassDialog(this, lastGlassBlockSize, lastGlassIntensity);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            int blockSize = dialog.getSelectedBlockSize();
            float intensity = dialog.getSelectedIntensity();

            lastGlassBlockSize = blockSize;
            lastGlassIntensity = intensity;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    GlassFilter filter = new GlassFilter(
                            GlassFilter.GlassType.SHATTERED,
                            blockSize,
                            intensity
                    );
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }


    private void applyEmbossFilter() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EmbossDialog dialog = new EmbossDialog(this, lastEmbossDirection, lastEmbossIntensity);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            EmbossFilter.Direction direction = dialog.getSelectedDirection();
            float intensity = dialog.getSelectedIntensity();

            lastEmbossDirection = direction;
            lastEmbossIntensity = intensity;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    EmbossFilter filter = new EmbossFilter(direction, intensity);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Применение фильтра выделения границ с диалогом
     */
    private void applyEdgeDetection() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EdgeDetectionDialog dialog = new EdgeDetectionDialog(this, lastEdgeOperator, lastEdgeThreshold);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            EdgeDetectionFilter.Operator operator = dialog.getSelectedOperator();
            int threshold = dialog.getSelectedThreshold();

            lastEdgeOperator = operator;
            lastEdgeThreshold = threshold;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    EdgeDetectionFilter filter = new EdgeDetectionFilter(operator, threshold);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Применение поворота изображения с диалогом
     */
    private void applyRotation() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Предупреждение", JOptionPane.WARNING_MESSAGE);
            return;
        }

        RotationDialog dialog = new RotationDialog(this, lastRotationAngle);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            double angle = dialog.getAngleValue();
            lastRotationAngle = angle;

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    RotationFilter filter = new RotationFilter(angle);
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();
                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;
                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(),
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void applyOrderedDithering() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this, "Сначала загрузите изображение");
            return;
        }

        OrderedDitheringDialog dialog = new OrderedDitheringDialog(
                this, lastOrderedRed, lastOrderedGreen, lastOrderedBlue
        );
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            lastOrderedRed = dialog.getRedLevels();
            lastOrderedGreen = dialog.getGreenLevels();
            lastOrderedBlue = dialog.getBlueLevels();

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<BufferedImage, Void> worker = new SwingWorker<BufferedImage, Void>() {
                @Override
                protected BufferedImage doInBackground() throws Exception {
                    BufferedImage input = applyToOriginal ? originalImage : currentImage;
                    OrderedDitheringFilter filter = new OrderedDitheringFilter(
                            lastOrderedRed, lastOrderedGreen, lastOrderedBlue
                    );
                    return filter.apply(input);
                }

                @Override
                protected void done() {
                    try {
                        BufferedImage result = get();


                        processedImage = result;
                        currentImage = result;
                        showingOriginal = false;

                        updateImageDisplay();
                        setCursor(Cursor.getDefaultCursor());
                    } catch (Exception e) {
                        setCursor(Cursor.getDefaultCursor());
                        JOptionPane.showMessageDialog(ICGFilterApp.this,
                                "Ошибка: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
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