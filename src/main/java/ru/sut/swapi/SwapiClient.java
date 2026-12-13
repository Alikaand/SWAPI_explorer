package ru.sut.swapi;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.swapi.dto.SearchResponse;

/**
 * Клиент SWAPI. Отправляет запросы через Rest Assured, получает JSON-строку
 * и превращает её в DTO с помощью Jackson.
 */
public class SwapiClient {

    private static final Logger LOG = LogManager.getLogger(SwapiClient.class);

    public static final String BASE_URI = "https://swapi.dev/api";

    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int SOCKET_TIMEOUT_MS = 10_000;

    private final ObjectMapper mapper;
    private final RequestSpecification spec;
    private final Map<String, Object> cache = new HashMap<>();
    private int requestCounter;

    /**
     * Создаёт клиента: настраивает Jackson (snake_case) и Rest Assured
     * (базовый адрес, заголовок Accept, тайм-ауты).
     */
    public SwapiClient() {
        this.mapper = new ObjectMapper();
        // поля Java в camelCase <-> поля JSON в snake_case (hair_color -> hairColor)
        this.mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        RestAssuredConfig config = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", CONNECT_TIMEOUT_MS)
                        .setParam("http.socket.timeout", SOCKET_TIMEOUT_MS));

        this.spec = new RequestSpecBuilder()
                .setConfig(config)
                .setBaseUri(BASE_URI)
                .setAccept(ContentType.JSON)
                .build();
    }

    /**
     * Выполняет поиск по коллекции: {@code GET /{resource}/?search={term}}.
     *
     * @param type     тип ресурса
     * @param term     поисковая строка
     * @param dtoClass класс DTO элементов результата
     * @param <T>      тип DTO
     * @return найденные объекты (список может быть пустым)
     * @throws SwapiException при сетевой ошибке, коде ответа не 200 или неверном JSON
     */
    public <T> List<T> search(ResourceType type, String term, Class<T> dtoClass) {
        String url = BASE_URI + "/" + type.getPath() + "/";
        Response response = executeGet(url, term);
        return parseSearchResults(response.asString(), dtoClass);
    }

    /**
     * Разбирает ответ поиска. Отсутствующий или пустой список результатов
     * считается пустым результатом, а не ошибкой.
     *
     * @param json     тело ответа
     * @param dtoClass класс DTO элементов
     * @param <T>      тип DTO
     * @return найденные объекты (список может быть пустым)
     * @throws SwapiException если JSON повреждён
     */
    <T> List<T> parseSearchResults(String json, Class<T> dtoClass) {
        JavaType javaType = mapper.getTypeFactory()
                .constructParametricType(SearchResponse.class, dtoClass);
        SearchResponse<T> page = parse(json, javaType);
        if (page.getResults() == null) {
            LOG.warn("В ответе поиска нет списка results");
            return new ArrayList<>();
        }
        return new ArrayList<>(page.getResults());
    }

    /**
     * Загружает один объект по полной ссылке из JSON. Ссылка проверяется
     * (допустим только домен SWAPI), повторные запросы берутся из кэша.
     *
     * @param url      ссылка на объект
     * @param dtoClass класс DTO
     * @param <T>      тип DTO
     * @return объект DTO
     * @throws SwapiException если ссылка недопустима или запрос не удался
     */
    public <T> T getByUrl(String url, Class<T> dtoClass) {
        String secureUrl = url.replaceFirst("^http://", "https://");
        if (!secureUrl.startsWith(BASE_URI + "/")) {
            // ссылки приходят из внешних данных, поэтому ходим только на сам SWAPI
            LOG.warn("Отклонена ссылка вне домена SWAPI: {}", url);
            throw new SwapiException("Ссылка вне домена SWAPI отклонена: " + url);
        }
        Object cached = cache.get(secureUrl);
        if (cached != null) {
            LOG.debug("Объект взят из кэша: {}", secureUrl);
            return dtoClass.cast(cached);
        }
        Response response = executeGet(secureUrl, null);
        T dto = parse(response.asString(), mapper.constructType(dtoClass));
        cache.put(secureUrl, dto);
        return dto;
    }

    /**
     * Возвращает число реально отправленных HTTP-запросов (без кэша).
     *
     * @return счётчик запросов
     */
    public int getRequestCounter() {
        return requestCounter;
    }

    /**
     * Отправляет GET-запрос и проверяет код ответа.
     *
     * @param url        полный адрес
     * @param searchTerm значение параметра search или {@code null}
     * @return ответ сервера с кодом 200
     * @throws SwapiException при сетевой ошибке или другом коде ответа
     */
    private Response executeGet(String url, String searchTerm) {
        requestCounter++;
        LOG.info("GET {}{}", url, searchTerm == null ? "" : "?search=" + searchTerm);
        Response response = sendRequest(url, searchTerm);
        checkResponse(response, url);
        return response;
    }

    /**
     * Отправляет GET-запрос; сетевые сбои превращает в {@link SwapiException}.
     *
     * @param url        полный адрес
     * @param searchTerm значение параметра search или {@code null}
     * @return ответ сервера (код ещё не проверен)
     */
    private Response sendRequest(String url, String searchTerm) {
        RequestSpecification request = RestAssured.given().spec(spec);
        if (searchTerm != null) {
            request.queryParam("search", searchTerm);
        }
        try {
            return request.when().get(url);
        } catch (Exception e) {
            LOG.error("Сетевая ошибка при запросе {}: {}", url, e.getMessage());
            throw new SwapiException("Не удалось выполнить запрос к " + url
                    + ": " + e.getMessage(), e);
        }
    }

    /**
     * Проверяет код ответа и наличие тела.
     *
     * @param response ответ сервера
     * @param url      адрес запроса (для сообщения)
     * @throws SwapiException если код не 200 или тело пустое
     */
    private void checkResponse(Response response, String url) {
        if (response.statusCode() != 200) {
            LOG.warn("Код ответа {} для {}", response.statusCode(), url);
            throw new SwapiException(describeStatus(response.statusCode()) + " (код "
                    + response.statusCode() + ", " + url + ")");
        }
        String body = response.asString();
        if (body == null || body.isBlank()) {
            LOG.warn("Пустое тело ответа для {}", url);
            throw new SwapiException("Сервер вернул пустой ответ (" + url + ")");
        }
    }

    /**
     * Подбирает понятное описание для кода ответа HTTP.
     *
     * @param code код ответа
     * @return текст для пользователя
     */
    private static String describeStatus(int code) {
        if (code == 404) {
            return "Объект не найден на сервере";
        }
        if (code == 429) {
            return "Превышен лимит запросов к SWAPI, повторите позже";
        }
        if (code >= 500) {
            return "Сервис SWAPI временно недоступен";
        }
        return "Неожиданный ответ сервера";
    }

    /**
     * Преобразует строку JSON в объект DTO с помощью Jackson.
     *
     * @param json     тело ответа
     * @param javaType целевой тип
     * @param <T>      тип результата
     * @return заполненный DTO
     * @throws SwapiException если JSON повреждён
     */
    private <T> T parse(String json, JavaType javaType) {
        try {
            T value = mapper.readValue(json, javaType);
            if (value == null) {
                throw new SwapiException("Сервер вернул пустой JSON");
            }
            return value;
        } catch (JsonProcessingException e) {
            LOG.error("Ошибка разбора JSON: {}", e.getOriginalMessage());
            throw new SwapiException("Ошибка разбора JSON: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * Разбирает JSON из строки (используется в тестах без сети).
     *
     * @param json     строка JSON
     * @param dtoClass класс DTO
     * @param <T>      тип DTO
     * @return заполненный DTO
     */
    public <T> T parseJson(String json, Class<T> dtoClass) {
        return parse(json, mapper.constructType(dtoClass));
    }
}
