package ru.sut.swapi;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Находит файл словаря: путь из аргумента, затем {@code data/dictionary.txt} в текущей
 * папке, затем та же папка рядом с jar-файлом. Благодаря этому приложение запускается
 * корректно, даже если его стартовали не из папки с данными.
 */
public final class DictionaryLocator {

    private static final Path DEFAULT = Paths.get("data", "dictionary.txt");

    private DictionaryLocator() {
    }

    /**
     * Определяет путь к файлу словаря.
     *
     * @param args аргументы командной строки; первый, если есть, — явный путь к файлу
     * @return найденный путь (или путь по умолчанию, если файл нигде не найден)
     */
    public static Path locate(String[] args) {
        if (args.length > 0) {
            return Paths.get(args[0]);
        }
        if (Files.isRegularFile(DEFAULT)) {
            return DEFAULT;
        }
        Path besideJar = applicationDirectory().resolve(DEFAULT);
        return Files.isRegularFile(besideJar) ? besideJar : DEFAULT;
    }

    /**
     * Возвращает папку, в которой лежит jar-файл (или папку с классами при запуске из IDE).
     *
     * @return папка приложения; текущая папка, если определить не удалось
     */
    private static Path applicationDirectory() {
        try {
            Path location = Paths.get(DictionaryLocator.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            return Files.isDirectory(location) ? location : location.toAbsolutePath().getParent();
        } catch (URISyntaxException | RuntimeException e) {
            return Paths.get(".");
        }
    }
}
