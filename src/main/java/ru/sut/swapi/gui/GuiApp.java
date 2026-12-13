package ru.sut.swapi.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.swapi.DictionaryLocator;
import ru.sut.swapi.DictionaryReloader;
import ru.sut.swapi.InfoService;
import ru.sut.swapi.QueryDictionary;
import ru.sut.swapi.QueryEntry;
import ru.sut.swapi.SwapiClient;

/**
 * Минимальный графический интерфейс на JavaFX: поле ввода, кнопки «Найти» и
 * «Показать словарь», список слов словаря и область вывода справки.
 */
public class GuiApp extends Application {

    private static final Logger LOG = LogManager.getLogger(GuiApp.class);
    private static final Path DICTIONARY_PATH = DictionaryLocator.locate(new String[0]);

    private DictionaryReloader reloader;
    private QueryDictionary dictionary;
    private SwapiClient client;
    private InfoService service;

    private final TextField input = new TextField();
    private final Button findButton = new Button("Найти");
    private final Button dictionaryButton = new Button("Показать словарь");
    private final Button reloadButton = new Button("Обновить словарь");
    private final ListView<String> words = new ListView<>();
    private final TextArea output = new TextArea();
    private final Label status = new Label();

    /**
     * Создаёт окно приложения и подключает обработчики событий.
     *
     * @param stage главное окно
     */
    @Override
    public void start(Stage stage) {
        if (!loadDictionary()) {
            showFatalError();
            return;
        }
        client = new SwapiClient();
        service = new InfoService(client);
        LOG.info("Графический интерфейс запущен, слов в словаре: {}", dictionary.size());
        configureControls();
        stage.setTitle("SWAPI Explorer");
        stage.setScene(new Scene(buildRoot(), 900, 600));
        stage.show();
    }

    /**
     * Собирает корневую панель окна из верхней панели, списка слов и области вывода.
     *
     * @return корневая панель
     */
    private BorderPane buildRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setTop(buildTopPanel());
        root.setLeft(buildWordList());
        root.setCenter(output);
        root.setBottom(status);
        BorderPane.setMargin(output, new Insets(10, 0, 10, 10));
        return root;
    }

    /**
     * Загружает словарь из файла.
     *
     * @return {@code true}, если словарь загружен
     */
    private boolean loadDictionary() {
        try {
            reloader = new DictionaryReloader(DICTIONARY_PATH);
            dictionary = reloader.get();
            return true;
        } catch (IOException | RuntimeException e) {
            LOG.error("Словарь не загружен из {}: {}", DICTIONARY_PATH, e.getMessage());
            return false;
        }
    }

    /** Показывает сообщение об ошибке загрузки словаря и закрывает приложение. */
    private void showFatalError() {
        Alert alert = new Alert(Alert.AlertType.ERROR,
                "Не удалось загрузить словарь " + DICTIONARY_PATH);
        alert.showAndWait();
    }

    /** Настраивает поля и кнопки: подсказки, действия, шрифт области вывода. */
    private void configureControls() {
        input.setPromptText("Введите слово из словаря, например: йода");
        input.setOnAction(event -> search(input.getText()));
        findButton.setOnAction(event -> search(input.getText()));
        dictionaryButton.setOnAction(event -> showDictionaryFile());
        reloadButton.setOnAction(event -> reloadDictionaryManually());
        output.setEditable(false);
        output.setWrapText(true);
        output.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 13;");
        status.setText("Слов в словаре: " + dictionary.size());
    }

    /**
     * Строит верхнюю панель с полем ввода и кнопками.
     *
     * @return готовая панель
     */
    private HBox buildTopPanel() {
        HBox.setHgrow(input, Priority.ALWAYS);
        HBox panel = new HBox(8, input, findButton, dictionaryButton, reloadButton);
        panel.setPadding(new Insets(0, 0, 10, 0));
        return panel;
    }

    /**
     * Строит список слов словаря; щелчок по слову запускает поиск.
     *
     * @return панель со списком
     */
    private VBox buildWordList() {
        fillWordList();
        words.setOnMouseClicked(event -> {
            String selected = words.getSelectionModel().getSelectedItem();
            if (selected != null) {
                input.setText(selected);
                search(selected);
            }
        });
        VBox box = new VBox(5, new Label("Словарь запросов"), words);
        box.setPrefWidth(230);
        VBox.setVgrow(words, Priority.ALWAYS);
        return box;
    }

    /**
     * Ищет слово в словаре и запускает запрос к SWAPI в фоновом потоке,
     * чтобы окно не зависало.
     *
     * @param text введённая строка
     */
    private void search(String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        LOG.info("Запрос из интерфейса: {}", text);
        refreshDictionary();
        Optional<QueryEntry> entry = dictionary.find(text);
        if (entry.isEmpty()) {
            LOG.warn("Запрос отсутствует в словаре: {}", text);
            output.setText(unknownWordMessage(text));
            return;
        }
        startBackgroundRequest(entry.get());
    }

    /** Заполняет список слов текущим словарём. */
    private void fillWordList() {
        words.getItems().setAll(dictionary.all().stream().map(QueryEntry::alias).toList());
    }

    /** Подхватывает изменения файла словаря, если он был отредактирован. */
    private void refreshDictionary() {
        QueryDictionary fresh = reloader.get();
        if (fresh != dictionary) {
            dictionary = fresh;
            fillWordList();
            status.setText("Словарь обновлён, слов: " + dictionary.size());
        }
    }

    /** Принудительно перечитывает файл словаря (кнопка «Обновить словарь»). */
    private void reloadDictionaryManually() {
        try {
            dictionary = reloader.reload();
            fillWordList();
            status.setText("Словарь перечитан, слов: " + dictionary.size());
        } catch (IOException | RuntimeException e) {
            LOG.error("Словарь не перечитан: {}", e.getMessage());
            output.setText("Не удалось обновить словарь: " + e.getMessage());
        }
    }

    /**
     * Формирует сообщение для слова, которого нет в словаре.
     *
     * @param text введённая строка
     * @return текст сообщения с подсказками
     */
    private String unknownWordMessage(String text) {
        List<String> hints = dictionary.suggest(text, 3);
        String message = "Запрос «" + text + "» отсутствует в словаре.";
        if (!hints.isEmpty()) {
            message += "\nВозможно, вы имели в виду: " + String.join(", ", hints);
        }
        return message + "\nКнопка «Показать словарь» покажет файл со всеми запросами.";
    }

    /**
     * Выполняет запрос к SWAPI в отдельном потоке и выводит результат.
     *
     * @param entry запись словаря
     */
    private void startBackgroundRequest(QueryEntry entry) {
        setBusy(true);
        int before = client.getRequestCounter();
        Task<String> task = createTask(entry);
        task.setOnSucceeded(event -> showResult(task.getValue(), before));
        task.setOnFailed(event -> showFailure(entry, task.getException()));
        Thread worker = new Thread(task, "swapi-request");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Создаёт задачу, которая формирует справку по записи словаря.
     *
     * @param entry запись словаря
     * @return задача для выполнения в фоновом потоке
     */
    private Task<String> createTask(QueryEntry entry) {
        return new Task<>() {
            @Override
            protected String call() {
                return service.describe(entry);
            }
        };
    }

    /**
     * Показывает готовую справку и число выполненных запросов.
     *
     * @param text           текст справки
     * @param requestsBefore значение счётчика запросов до начала работы
     */
    private void showResult(String text, int requestsBefore) {
        output.setText(text);
        status.setText("Запросов к API для этого ответа: "
                + (client.getRequestCounter() - requestsBefore));
        setBusy(false);
    }

    /**
     * Показывает сообщение об ошибке вместо справки.
     *
     * @param entry запись словаря
     * @param error причина сбоя
     */
    private void showFailure(QueryEntry entry, Throwable error) {
        LOG.error("Ошибка запроса «{}»: {}", entry.alias(), error.getMessage());
        output.setText("Ошибка: " + error.getMessage());
        status.setText("Запрос завершился ошибкой");
        setBusy(false);
    }

    /**
     * Блокирует или разблокирует элементы управления на время запроса.
     *
     * @param busy {@code true}, пока выполняется запрос
     */
    private void setBusy(boolean busy) {
        findButton.setDisable(busy);
        input.setDisable(busy);
        if (busy) {
            status.setText("Выполняется запрос к SWAPI…");
        }
    }

    /** Показывает в области вывода содержимое файла словаря (читает его с диска). */
    private void showDictionaryFile() {
        try {
            List<String> lines = Files.readAllLines(DICTIONARY_PATH, StandardCharsets.UTF_8);
            output.setText("Содержимое файла " + DICTIONARY_PATH + ":\n\n" + String.join("\n", lines));
        } catch (IOException e) {
            LOG.error("Файл словаря не прочитан: {}", e.getMessage());
            output.setText("Не удалось прочитать файл словаря: " + e.getMessage());
        }
    }
}
