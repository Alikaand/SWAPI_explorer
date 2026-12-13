package ru.sut.swapi;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Точка входа: консольный диалог с пользователем. */
public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);
    private static final Path DEFAULT_DICTIONARY = Paths.get("data", "dictionary.txt");

    /**
     * Точка входа приложения. Загружает словарь запросов, создаёт клиента SWAPI
     * и запускает консольный диалог с пользователем.
     *
     * @param args необязательный первый аргумент — путь к файлу словаря
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Path dictionaryPath = args.length > 0 ? Paths.get(args[0]) : DEFAULT_DICTIONARY;

        QueryDictionary dictionary;
        try {
            dictionary = QueryDictionary.load(dictionaryPath);
        } catch (IOException | RuntimeException e) {
            LOG.error("Словарь не загружен из {}: {}", dictionaryPath, e.getMessage());
            out.println("Не удалось загрузить словарь из " + dictionaryPath + ": " + e.getMessage());
            return;
        }

        LOG.info("Приложение запущено, слов в словаре: {}", dictionary.size());
        SwapiClient client = new SwapiClient();
        InfoService service = new InfoService(client);

        out.println("SWAPI Explorer. Слов в словаре: " + dictionary.size());
        out.println("Введите запрос, «список» — показать словарь, «помощь» — справка, «выход» — завершить.");

        try (Scanner in = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                out.print("> ");
                if (!in.hasNextLine()) {
                    break;
                }
                String input = in.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                String command = QueryDictionary.normalize(input);
                if (command.equals("выход") || command.equals("exit")
                        || command.equals("quit")) {
                    break;
                } else if (command.equals("помощь") || command.equals("help")) {
                    printHelp(out);
                } else if (command.equals("список") || command.equals("list")) {
                    printDictionary(out, dictionaryPath);
                } else {
                    handleQuery(out, dictionary, service, client, input);
                }
            }
        }
        LOG.info("Работа завершена, HTTP-запросов за сеанс: {}", client.getRequestCounter());
        out.println("До встречи! Выполнено HTTP-запросов: " + client.getRequestCounter());
    }

    /**
     * Обрабатывает слово пользователя: ищет его в словаре, запрашивает данные
     * у SWAPI и выводит справку. Для неизвестного слова показывает подсказки.
     *
     * @param out        поток вывода
     * @param dictionary словарь запросов
     * @param service    сервис формирования справки
     * @param client     клиент SWAPI (нужен для счётчика запросов)
     * @param input      строка, введённая пользователем
     */
    private static void handleQuery(PrintStream out, QueryDictionary dictionary,
                                    InfoService service, SwapiClient client, String input) {
        LOG.info("Запрос пользователя: {}", input);
        Optional<QueryEntry> entry = dictionary.find(input);
        if (entry.isEmpty()) {
            LOG.warn("Запрос отсутствует в словаре: {}", input);
            out.println("Запрос «" + input + "» отсутствует в словаре.");
            List<String> hints = dictionary.suggest(input, 3);
            if (!hints.isEmpty()) {
                out.println("Возможно, вы имели в виду: " + String.join(", ", hints));
            }
            out.println("Команда «список» покажет все доступные запросы.");
            return;
        }
        int before = client.getRequestCounter();
        try {
            out.println(service.describe(entry.get()));
            out.println("(запросов к API для этого ответа: "
                    + (client.getRequestCounter() - before) + ")");
        } catch (SwapiException e) {
            LOG.error("Запрос «{}» завершился ошибкой: {}", input, e.getMessage());
            out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Читает файл словаря с диска и выводит его на экран (команда «список»).
     *
     * @param out  поток вывода
     * @param path путь к файлу словаря
     */
    private static void printDictionary(PrintStream out, Path path) {
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            out.println("Содержимое файла " + path + ":");
            lines.forEach(out::println);
        } catch (IOException e) {
            out.println("Не удалось прочитать файл словаря: " + e.getMessage());
        }
    }

    /**
     * Выводит краткую справку по командам приложения.
     *
     * @param out поток вывода
     */
    private static void printHelp(PrintStream out) {
        out.println("Команды: список (list), помощь (help), выход (exit).");
        out.println("Любое слово из словаря возвращает справку по персонажу, планете, фильму,");
        out.println("расе, звездолёту или транспорту. Регистр и буква «ё» не важны.");
    }
}
