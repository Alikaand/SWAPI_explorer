package ru.sut.swapi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Словарь допустимых запросов: загружается из текстового файла UTF-8. */
public class QueryDictionary {

    public static final int MIN_SIZE = 15;
    public static final int MAX_SIZE = 50;

    private final Map<String, QueryEntry> entries = new LinkedHashMap<>();

    /**
     * Приводит строку к единому виду: нижний регистр, «ё» заменяется на «е»,
     * подряд идущие пробелы сворачиваются в один.
     *
     * @param raw исходная строка, может быть {@code null}
     * @return нормализованная строка (пустая, если {@code raw} равен {@code null})
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase().replace('ё', 'е').replaceAll("\\s+", " ");
    }

    /**
     * Загружает словарь из текстового файла в кодировке UTF-8.
     *
     * @param file путь к файлу словаря
     * @return готовый словарь
     * @throws IOException если файл не удалось прочитать
     */
    public static QueryDictionary load(Path file) throws IOException {
        return fromLines(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    /**
     * Строит словарь из строк формата «псевдоним|тип|поисковая строка».
     * Комментарии (начинаются с #) и пустые строки пропускаются.
     *
     * @param lines строки файла словаря
     * @return готовый словарь
     * @throws IllegalArgumentException если строка имеет неверный формат
     * @throws IllegalStateException    если размер словаря вне диапазона от 15 до 50
     */
    public static QueryDictionary fromLines(List<String> lines) {
        QueryDictionary dictionary = new QueryDictionary();
        int number = 0;
        for (String line : lines) {
            number++;
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                QueryEntry entry = parseLine(trimmed, number);
                dictionary.entries.put(normalize(entry.alias()), entry);
            }
        }
        dictionary.checkSize();
        return dictionary;
    }

    /**
     * Разбирает одну строку словаря.
     *
     * @param line   непустая строка без комментария
     * @param number номер строки в файле (для сообщения об ошибке)
     * @return запись словаря
     * @throws IllegalArgumentException если формат строки неверный
     */
    private static QueryEntry parseLine(String line, int number) {
        String[] parts = line.split("\\|");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Строка " + number
                    + ": ожидался формат «псевдоним|тип|поиск»");
        }
        return new QueryEntry(parts[0].trim(), ResourceType.fromPath(parts[1]), parts[2].trim());
    }

    /**
     * Проверяет, что размер словаря укладывается в допустимый диапазон.
     *
     * @throws IllegalStateException если слов меньше минимума или больше максимума
     */
    private void checkSize() {
        if (size() < MIN_SIZE || size() > MAX_SIZE) {
            throw new IllegalStateException("Размер словаря должен быть от " + MIN_SIZE
                    + " до " + MAX_SIZE + ", сейчас: " + size());
        }
    }

    /**
     * Возвращает количество слов в словаре.
     *
     * @return число записей
     */
    public int size() {
        return entries.size();
    }

    /**
     * Возвращает все записи словаря в порядке их следования в файле.
     *
     * @return копия списка записей
     */
    public List<QueryEntry> all() {
        return new ArrayList<>(entries.values());
    }

    /**
     * Ищет запись по слову пользователя с учётом нормализации.
     *
     * @param userInput введённая строка
     * @return запись словаря или пустой {@link Optional}, если слова нет
     */
    public Optional<QueryEntry> find(String userInput) {
        return Optional.ofNullable(entries.get(normalize(userInput)));
    }

    /**
     * Подбирает подсказки для опечаток: псевдонимы, которые содержат введённую
     * строку или отличаются от неё не более чем на три правки.
     *
     * @param userInput введённая строка
     * @param limit     максимальное число подсказок
     * @return список похожих псевдонимов
     */
    public List<String> suggest(String userInput, int limit) {
        String needle = normalize(userInput);
        return entries.values().stream()
                .map(QueryEntry::alias)
                .filter(alias -> isSimilar(normalize(alias), needle))
                .limit(limit)
                .toList();
    }

    /**
     * Проверяет, похожи ли две нормализованные строки.
     *
     * @param key    псевдоним из словаря
     * @param needle введённая строка
     * @return {@code true}, если строки похожи
     */
    private static boolean isSimilar(String key, String needle) {
        return key.contains(needle) || needle.contains(key) || levenshtein(key, needle) <= 3;
    }

    /**
     * Вычисляет расстояние Левенштейна между двумя строками.
     *
     * @param a первая строка
     * @param b вторая строка
     * @return минимальное число вставок, удалений и замен символов
     */
    static int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[b.length()];
    }
}
