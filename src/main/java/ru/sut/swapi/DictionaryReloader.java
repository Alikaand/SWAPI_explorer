package ru.sut.swapi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Хранит загруженный словарь и следит за файлом: если файл изменился,
 * при следующем обращении словарь перечитывается автоматически.
 */
public class DictionaryReloader {

    private static final Logger LOG = LogManager.getLogger(DictionaryReloader.class);

    private final Path path;
    private QueryDictionary current;
    private FileTime loadedAt;

    /**
     * Загружает словарь из файла.
     *
     * @param path путь к файлу словаря
     * @throws IOException если файл не удалось прочитать
     */
    public DictionaryReloader(Path path) throws IOException {
        this.path = path;
        this.current = QueryDictionary.load(path);
        this.loadedAt = Files.getLastModifiedTime(path);
    }

    /**
     * Возвращает актуальный словарь. Если файл изменился с последней загрузки,
     * словарь перечитывается; при ошибке в новом файле остаётся прежний словарь.
     *
     * @return текущий словарь
     */
    public QueryDictionary get() {
        try {
            FileTime modified = Files.getLastModifiedTime(path);
            if (!modified.equals(loadedAt)) {
                loadedAt = modified;
                current = QueryDictionary.load(path);
                LOG.info("Файл словаря изменён, словарь обновлён, слов: {}", current.size());
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Словарь не обновлён, используется прежний: {}", e.getMessage());
        }
        return current;
    }

    /**
     * Принудительно перечитывает файл словаря.
     *
     * @return обновлённый словарь
     * @throws IOException если файл не удалось прочитать
     */
    public QueryDictionary reload() throws IOException {
        QueryDictionary fresh = QueryDictionary.load(path);
        current = fresh;
        loadedAt = Files.getLastModifiedTime(path);
        LOG.info("Словарь перечитан по команде, слов: {}", current.size());
        return current;
    }
}
