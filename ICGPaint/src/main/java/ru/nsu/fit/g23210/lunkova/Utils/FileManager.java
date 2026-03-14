package ru.nsu.fit.g23210.lunkova.Utils;

import ru.nsu.fit.g23210.lunkova.CanvasModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class FileManager {
    private final JFrame parent;
    private final CanvasModel model;
    private final DrawingPanel panel;

    private File currentFile = null;

    public FileManager(JFrame parent, CanvasModel model, DrawingPanel panel) {
        this.parent = parent;
        this.model = model;
        this.panel = panel;
        updateParentTitle();
    }

    public boolean confirmDiscardChanges() {
        if (!model.isDirty()) return true;

        int result = JOptionPane.showConfirmDialog(
                parent,
                "Есть несохранённые изменения. Продолжить без сохранения?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }

    public void openImage() {
        if (!confirmDiscardChanges()) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Открыть изображение");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Images (png, jpg, jpeg, bmp, gif)",
                "png", "jpg", "jpeg", "bmp", "gif"
        ));

        int result = chooser.showOpenDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try {
            BufferedImage loaded = ImageIO.read(file);
            if (loaded == null) throw new IOException("Unsupported/invalid image");


            BufferedImage rgb = new BufferedImage(loaded.getWidth(), loaded.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = rgb.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
            g.drawImage(loaded, 0, 0, null);
            g.dispose();

            model.setImage(rgb);
            currentFile = file;
            panel.onImageReplaced();


            JOptionPane.showMessageDialog(parent, "Изображение успешно загружено", "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Не удалось загрузить изображение.\nФайл поврежден или имеет неподдерживаемый формат.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    public void saveImage() {
        if (currentFile == null) {
            saveImageAs();
            return;
        }
        try {
            ImageIO.write(model.getImage(), "png", currentFile);
            model.markSaved();
            updateParentTitle();
            JOptionPane.showMessageDialog(parent, "Изображение успешно сохранено", "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Не удалось сохранить изображение.", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void saveImageAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить изображение");
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Image ", "png"));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getAbsolutePath() + ".png");
        }

        try {
            ImageIO.write(model.getImage(), "png", file);
            currentFile = file;
            model.markSaved();
            updateParentTitle();
            JOptionPane.showMessageDialog(parent, "Изображение успешно сохранено", "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Не удалось сохранить изображение.", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateParentTitle() {
        String name = (currentFile != null) ? currentFile.getName() : "Новый файл";
        String dirtyMark = model.isDirty() ? " !" : "";
        parent.setTitle("ICGPaint - " + name + dirtyMark);
    }
}