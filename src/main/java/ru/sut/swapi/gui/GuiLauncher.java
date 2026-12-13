package ru.sut.swapi.gui;

import javafx.application.Application;

/**
 * Отдельная точка входа для графического интерфейса. Нужна, потому что главный класс
 * приложения JavaFX нельзя запускать напрямую, когда библиотеки лежат в classpath.
 */
public final class GuiLauncher {

    private GuiLauncher() {
    }

    /**
     * Запускает графический интерфейс.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Application.launch(GuiApp.class, args);
    }
}
