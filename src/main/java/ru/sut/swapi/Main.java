package ru.sut.swapi;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Точка входа: консольный диалог с пользователем. */
public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);

    /** Объекты, которые нужны на протяжении всего диалога. */
    private record Session(PrintStream out, DictionaryReloader reloader,
                           SwapiClient client, InfoService service, Path dictionaryPath) {
    }

    /**
     * Точка входа приложения. Загружает словарь запросов, создаёт клиента SWAPI
     * и запускает консольный диалог с пользователем.
     *
     * @param args необязательный первый аргумент — путь к файлу словаря
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Path path = DictionaryLocator.locate(args);
        DictionaryReloader reloader = openDictionary(out, path);
        if (reloader == null) {
            return;
        }
        SwapiClient client = new SwapiClient();
        Session session = new Session(out, reloader, client, new InfoService(client), path);
        LOG.info("Приложение запущено, слов в словаре: {}", reloader.get().size());
        runDialog(session);
        LOG.info("Работа завершена, HTTP-запросов за сеанс: {}", client.getRequestCounter());
        out.println("До встречи! Выполнено HTTP-запросов: " + client.getRequestCounter());
    }

    /**
     * Загружает словарь; при ошибке сообщает о ней пользователю.
     *
     * @param out  поток вывода
     * @param path путь к файлу словаря
     * @return хранитель словаря или {@code null}, если загрузить не удалось
     */
    private static DictionaryReloader openDictionary(PrintStream out, Path path) {
        try {
            return new DictionaryReloader(path);
        } catch (IOException | RuntimeException e) {
            LOG.error("Словарь не загружен из {}: {}", path, e.getMessage());
            out.println("Не удалось загрузить словарь из " + path + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Главный цикл: читает строки пользователя, пока он не введёт команду выхода.
     *
     * @param session объекты диалога
     */
    private static void runDialog(Session session) {
        PrintStream out = session.out();
        out.println("SWAPI Explorer. Слов в словаре: " + session.reloader().get().size());
        out.println("Введите запрос, «список» — показать словарь, «обновить» — перечитать словарь, "
                + "«помощь» — справка, «выход» — завершить.");
        try (Scanner in = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean running = true;
            while (running) {
                out.print("> ");
                running = in.hasNextLine() && handleLine(session, in.nextLine().trim());
            }
        }
    }

    /**
     * Обрабатывает одну введённую строку: команду или слово из словаря.
     *
     * @param session объекты диалога
     * @param input   введённая строка
     * @return {@code false}, если пользователь попросил завершить работу
     */
    private static boolean handleLine(Session session, String input) {
        if (input.isEmpty()) {
            return true;
        }
        switch (QueryDictionary.normalize(input)) {
            case "выход", "exit", "quit" -> {
                return false;
            }
            case "помощь", "help" -> printHelp(session.out());
            case "список", "list" -> printDictionary(session.out(), session.dictionaryPath());
            case "обновить", "reload" -> reloadDictionary(session.out(), session.reloader());
            default -> handleQuery(session, input);
        }
        return true;
    }

    /**
     * Обрабатывает слово пользователя: ищет его в словаре и выводит справку
     * или подсказки, если слова нет.
     *
     * @param session объекты диалога
     * @param input   строка, введённая пользователем
     */
    private static void handleQuery(Session session, String input) {
        LOG.info("Запрос пользователя: {}", input);
        QueryDictionary dictionary = session.reloader().get();
        Optional<QueryEntry> entry = dictionary.find(input);
        if (entry.isEmpty()) {
            LOG.warn("Запрос отсутствует в словаре: {}", input);
            printUnknown(session.out(), dictionary, input);
        } else {
            printReport(session, entry.get(), input);
        }
    }

    /**
     * Сообщает, что слова нет в словаре, и предлагает похожие.
     *
     * @param out        поток вывода
     * @param dictionary словарь запросов
     * @param input      введённая строка
     */
    private static void printUnknown(PrintStream out, QueryDictionary dictionary, String input) {
        out.println("Запрос «" + input + "» отсутствует в словаре.");
        List<String> hints = dictionary.suggest(input, 3);
        if (!hints.isEmpty()) {
            out.println("Возможно, вы имели в виду: " + String.join(", ", hints));
        }
        out.println("Команда «список» покажет все доступные запросы.");
    }

    /**
     * Запрашивает данные у SWAPI и выводит справку. Любая ошибка превращается
     * в сообщение, программа продолжает работу.
     *
     * @param session объекты диалога
     * @param entry   запись словаря
     * @param input   введённая строка (для журнала)
     */
    private static void printReport(Session session, QueryEntry entry, String input) {
        PrintStream out = session.out();
        int before = session.client().getRequestCounter();
        try {
            out.println(session.service().describe(entry));
            out.println("(запросов к API для этого ответа: "
                    + (session.client().getRequestCounter() - before) + ")");
        } catch (SwapiException e) {
            LOG.error("Запрос «{}» завершился ошибкой: {}", input, e.getMessage());
            out.println("Ошибка: " + e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Непредвиденная ошибка при запросе «{}»", input, e);
            out.println("Непредвиденная ошибка: " + e.getMessage());
        }
    }

    /**
     * Принудительно перечитывает файл словаря (команда «обновить»).
     *
     * @param out      поток вывода
     * @param reloader хранитель словаря
     */
    private static void reloadDictionary(PrintStream out, DictionaryReloader reloader) {
        try {
            out.println("Словарь перечитан, слов: " + reloader.reload().size());
        } catch (IOException | RuntimeException e) {
            LOG.error("Словарь не перечитан: {}", e.getMessage());
            out.println("Не удалось перечитать словарь: " + e.getMessage());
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
        out.println("Команды: список (list), обновить (reload), помощь (help), выход (exit).");
        out.println("Любое слово из словаря возвращает справку по персонажу, планете, фильму,");
        out.println("расе, звездолёту или транспорту. Регистр и буква «ё» не важны.");
    }
}
