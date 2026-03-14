package ru.nsu.fit.g23210.lunkova.Tool;

public enum Tool {
    LINE("Линия"),
    STAMP("Штамп"),
    FILL("Заливка");

    private final String name;

    Tool(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}