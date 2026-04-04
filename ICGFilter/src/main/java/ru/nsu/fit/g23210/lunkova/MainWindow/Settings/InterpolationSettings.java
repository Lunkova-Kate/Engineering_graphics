package ru.nsu.fit.g23210.lunkova.MainWindow.Settings;

import ru.nsu.fit.g23210.lunkova.MainWindow.Settings.ImageScaler.InterpolationType;

public class InterpolationSettings {

    private InterpolationType currentType = InterpolationType.BILINEAR;

    public InterpolationSettings() {
        this.currentType = InterpolationType.BILINEAR;
    }

    public InterpolationType getCurrentType() {
        return currentType;
    }

    public void setCurrentType(InterpolationType type) {
        this.currentType = type;
    }

    public String getDisplayName() {
        return currentType.getDisplayName();
    }

}