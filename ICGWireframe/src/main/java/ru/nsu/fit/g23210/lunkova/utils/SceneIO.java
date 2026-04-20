package ru.nsu.fit.g23210.lunkova.utils;

import java.awt.geom.Point2D;
import java.io.*;
import java.util.Locale;

public class SceneIO {

    public static void save(File file, SceneData scene) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("ICG_WIREFRAME_SCENE");
            out.println(scene.n);
            out.println(scene.m);
            out.println(scene.m1);
            out.println(scene.rotationX);
            out.println(scene.rotationY);
            out.println(scene.rotationZ);
            out.println(scene.zn);
            out.println(scene.controlPoints.size());

            for (Point2D.Double p : scene.controlPoints) {
                out.printf(Locale.US, "%.10f %.10f%n", p.x, p.y);
            }
        }
    }

    public static SceneData load(File file) throws IOException {
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String header = in.readLine();
            if (!"ICG_WIREFRAME_SCENE".equals(header)) {
                throw new IOException("Некорректный формат файла");
            }

            SceneData scene = new SceneData();
            scene.n = Integer.parseInt(in.readLine());
            scene.m = Integer.parseInt(in.readLine());
            scene.m1 = Integer.parseInt(in.readLine());
            scene.rotationX = Double.parseDouble(in.readLine());
            scene.rotationY = Double.parseDouble(in.readLine());
            scene.rotationZ = Double.parseDouble(in.readLine());
            scene.zn = Double.parseDouble(in.readLine());

            int pointCount = Integer.parseInt(in.readLine());
            for (int i = 0; i < pointCount; i++) {
                String line = in.readLine();
                if (line == null) {
                    throw new IOException("Некорректный формат файла");
                }

                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    throw new IOException("Некорректный формат точки");
                }

                double x = Double.parseDouble(parts[0]);
                double y = Double.parseDouble(parts[1]);
                scene.controlPoints.add(new Point2D.Double(x, y));
            }

            return scene;
        } catch (NumberFormatException e) {
            throw new IOException("Некорректные данные в файле", e);
        }
    }
}
