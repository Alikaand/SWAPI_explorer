package ru.sut.swapi;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import ru.sut.swapi.dto.Film;
import ru.sut.swapi.dto.Person;
import ru.sut.swapi.dto.Planet;
import ru.sut.swapi.dto.Species;
import ru.sut.swapi.dto.Starship;
import ru.sut.swapi.dto.Vehicle;

/**
 * Прикладная логика: по записи словаря делает один или несколько запросов к SWAPI
 * и формирует текстовую справку из полей DTO (через get-методы).
 */
public class InfoService {

    private static final int LIST_LIMIT = 8;

    private final SwapiClient client;

    /**
     * Создаёт сервис.
     *
     * @param client клиент SWAPI
     */
    public InfoService(SwapiClient client) {
        this.client = client;
    }

    /**
     * Формирует справку по записи словаря, выбирая способ описания по типу ресурса.
     *
     * @param entry запись словаря
     * @return готовый текст справки
     */
    public String describe(QueryEntry entry) {
        return switch (entry.type()) {
            case PEOPLE -> describePerson(entry);
            case PLANETS -> describePlanet(entry);
            case FILMS -> describeFilm(entry);
            case SPECIES -> describeSpecies(entry);
            case STARSHIPS -> describeStarship(entry);
            case VEHICLES -> describeVehicle(entry);
        };
    }

    /**
     * Справка о персонаже: характеристики, планета, расы, фильмы, техника.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describePerson(QueryEntry entry) {
        List<Person> found = client.search(entry.type(), entry.searchTerm(), Person.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Person p = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Персонаж: " + p.getName());
        appendPersonTraits(sb, p);
        appendPersonLinks(sb, p);
        return sb.toString();
    }

    /**
     * Добавляет собственные характеристики персонажа.
     *
     * @param sb накопитель текста
     * @param p  персонаж
     */
    private void appendPersonTraits(StringBuilder sb, Person p) {
        line(sb, "Год рождения", p.getBirthYear());
        line(sb, "Пол", translate(p.getGender()));
        line(sb, "Рост", unit(p.getHeight(), "см"));
        line(sb, "Масса", unit(p.getMass(), "кг"));
        line(sb, "Цвет волос", translate(p.getHairColor()));
        line(sb, "Цвет глаз", translate(p.getEyeColor()));
        line(sb, "Цвет кожи", translate(p.getSkinColor()));
    }

    /**
     * Добавляет данные, которые требуют дополнительных запросов: планету, расы,
     * фильмы, звездолёты и транспорт.
     *
     * @param sb накопитель текста
     * @param p  персонаж
     */
    private void appendPersonLinks(StringBuilder sb, Person p) {
        if (p.getHomeworld() != null) {
            Planet home = client.getByUrl(p.getHomeworld(), Planet.class);
            line(sb, "Родная планета",
                    home.getName() + " (климат: " + home.getClimate() + ")");
        }
        line(sb, "Виды", names(p.getSpecies(), Species.class, Species::getName));
        line(sb, "Фильмы", filmTitles(p.getFilms()));
        line(sb, "Звездолёты", names(p.getStarships(), Starship.class, Starship::getName));
        line(sb, "Транспорт", names(p.getVehicles(), Vehicle.class, Vehicle::getName));
    }

    /**
     * Справка о планете: климат, местность, население, жители, фильмы.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describePlanet(QueryEntry entry) {
        List<Planet> found = client.search(entry.type(), entry.searchTerm(), Planet.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Planet p = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Планета: " + p.getName());
        line(sb, "Климат", p.getClimate());
        line(sb, "Местность", p.getTerrain());
        line(sb, "Гравитация", p.getGravity());
        line(sb, "Диаметр", unit(p.getDiameter(), "км"));
        line(sb, "Сутки", unit(p.getRotationPeriod(), "ч"));
        line(sb, "Год", unit(p.getOrbitalPeriod(), "суток"));
        line(sb, "Площадь воды", unit(p.getSurfaceWater(), "%"));
        line(sb, "Население", translate(p.getPopulation()));
        line(sb, "Известные жители", names(p.getResidents(), Person.class, Person::getName));
        line(sb, "Фильмы", filmTitles(p.getFilms()));
        return sb.toString();
    }

    /**
     * Справка о фильме: эпизод, режиссёр, дата, персонажи, планеты.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describeFilm(QueryEntry entry) {
        List<Film> found = client.search(entry.type(), entry.searchTerm(), Film.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Film f = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Фильм: " + f.getTitle());
        line(sb, "Эпизод", String.valueOf(f.getEpisodeId()));
        line(sb, "Режиссёр", f.getDirector());
        line(sb, "Продюсеры", f.getProducer());
        line(sb, "Дата выхода", f.getReleaseDate());
        line(sb, "Начало титров", shorten(f.getOpeningCrawl(), 220));
        line(sb, "Персонажей в базе",
                String.valueOf(f.getCharacters() == null ? 0 : f.getCharacters().size()));
        line(sb, "Некоторые персонажи", names(f.getCharacters(), Person.class, Person::getName));
        line(sb, "Планеты", names(f.getPlanets(), Planet.class, Planet::getName));
        line(sb, "Звездолёты", names(f.getStarships(), Starship.class, Starship::getName));
        return sb.toString();
    }

    /**
     * Справка о расе: классификация, язык, родная планета, представители.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describeSpecies(QueryEntry entry) {
        List<Species> found = client.search(entry.type(), entry.searchTerm(), Species.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Species s = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Раса: " + s.getName());
        appendSpeciesFacts(sb, s);
        appendSpeciesLinks(sb, s);
        return sb.toString();
    }

    /**
     * Добавляет собственные характеристики расы.
     *
     * @param sb накопитель текста
     * @param s  раса
     */
    private void appendSpeciesFacts(StringBuilder sb, Species s) {
        line(sb, "Классификация", s.getClassification());
        line(sb, "Статус", s.getDesignation());
        line(sb, "Язык", s.getLanguage());
        line(sb, "Средний рост", unit(s.getAverageHeight(), "см"));
        line(sb, "Продолжительность жизни", unit(s.getAverageLifespan(), "лет"));
    }

    /**
     * Добавляет данные, требующие дополнительных запросов: планету, представителей, фильмы.
     *
     * @param sb накопитель текста
     * @param s  раса
     */
    private void appendSpeciesLinks(StringBuilder sb, Species s) {
        if (s.getHomeworld() != null) {
            line(sb, "Родная планета",
                    client.getByUrl(s.getHomeworld(), Planet.class).getName());
        }
        line(sb, "Представители", names(s.getPeople(), Person.class, Person::getName));
        line(sb, "Фильмы", filmTitles(s.getFilms()));
    }

    /**
     * Справка о звездолёте: модель, характеристики, пилоты, фильмы.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describeStarship(QueryEntry entry) {
        List<Starship> found = client.search(entry.type(), entry.searchTerm(), Starship.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Starship s = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Звездолёт: " + s.getName());
        appendStarshipFacts(sb, s);
        line(sb, "Пилоты", names(s.getPilots(), Person.class, Person::getName));
        line(sb, "Фильмы", filmTitles(s.getFilms()));
        return sb.toString();
    }

    /**
     * Добавляет технические характеристики звездолёта.
     *
     * @param sb накопитель текста
     * @param s  звездолёт
     */
    private void appendStarshipFacts(StringBuilder sb, Starship s) {
        line(sb, "Модель", s.getModel());
        line(sb, "Производитель", s.getManufacturer());
        line(sb, "Класс", s.getStarshipClass());
        line(sb, "Стоимость", unit(s.getCostInCredits(), "кредитов"));
        line(sb, "Длина", unit(s.getLength(), "м"));
        line(sb, "Экипаж", s.getCrew());
        line(sb, "Пассажиры", s.getPassengers());
        line(sb, "Гиперпривод", s.getHyperdriveRating());
        line(sb, "Скорость (MGLT)", s.getMglt());
    }

    /**
     * Справка о наземной технике: модель, класс, пилоты, фильмы.
     *
     * @param entry запись словаря
     * @return текст справки
     */
    private String describeVehicle(QueryEntry entry) {
        List<Vehicle> found = client.search(entry.type(), entry.searchTerm(), Vehicle.class);
        if (found.isEmpty()) {
            return notFound(entry);
        }
        Vehicle v = found.get(0);
        StringBuilder sb = new StringBuilder();
        title(sb, "Транспорт: " + v.getName());
        line(sb, "Модель", v.getModel());
        line(sb, "Производитель", v.getManufacturer());
        line(sb, "Класс", v.getVehicleClass());
        line(sb, "Стоимость", unit(v.getCostInCredits(), "кредитов"));
        line(sb, "Длина", unit(v.getLength(), "м"));
        line(sb, "Экипаж", v.getCrew());
        line(sb, "Пилоты", names(v.getPilots(), Person.class, Person::getName));
        line(sb, "Фильмы", filmTitles(v.getFilms()));
        return sb.toString();
    }

    // ---------- вспомогательные методы ----------

    /**
     * Загружает фильмы по ссылкам и возвращает их названия в порядке эпизодов.
     *
     * @param urls ссылки на фильмы
     * @return строка вида «Эпизод 4 — A New Hope; …»
     */
    private String filmTitles(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return "нет данных";
        }
        return urls.stream()
                .map(url -> client.getByUrl(url, Film.class))
                .sorted(Comparator.comparingInt(Film::getEpisodeId))
                .map(film -> "Эпизод " + film.getEpisodeId() + " — " + film.getTitle())
                .collect(Collectors.joining("; "));
    }

    /**
     * Загружает объекты по ссылкам и возвращает их имена (не более восьми).
     *
     * @param urls   ссылки на объекты
     * @param type   класс DTO
     * @param getter метод, возвращающий имя объекта
     * @param <T>    тип DTO
     * @return имена через запятую; если элементов больше лимита, добавляется «и ещё N»
     */
    private <T> String names(List<String> urls, Class<T> type, Function<T, String> getter) {
        if (urls == null || urls.isEmpty()) {
            return "нет данных";
        }
        String result = urls.stream()
                .limit(LIST_LIMIT)
                .map(url -> getter.apply(client.getByUrl(url, type)))
                .collect(Collectors.joining(", "));
        if (urls.size() > LIST_LIMIT) {
            result += " и ещё " + (urls.size() - LIST_LIMIT);
        }
        return result;
    }

    /**
     * Сообщение о том, что сервер ничего не нашёл.
     *
     * @param entry запись словаря
     * @return текст сообщения
     */
    private static String notFound(QueryEntry entry) {
        return "По запросу «" + entry.alias() + "» сервер ничего не нашёл.";
    }

    /**
     * Добавляет в справку строку заголовка.
     *
     * @param sb   накопитель текста
     * @param text заголовок
     */
    private static void title(StringBuilder sb, String text) {
        sb.append(text).append(System.lineSeparator());
    }

    /**
     * Добавляет в справку строку «подпись: значение».
     *
     * @param sb    накопитель текста
     * @param label подпись
     * @param value значение (при {@code null} выводится «нет данных»)
     */
    private static void line(StringBuilder sb, String label, String value) {
        sb.append(String.format("%-24s %s%n", label + ":", value == null ? "нет данных" : value));
    }

    /**
     * Добавляет единицу измерения, если значение известно.
     *
     * @param value значение из JSON
     * @param unit  единица измерения
     * @return значение с единицей или перевод unknown / n/a
     */
    private static String unit(String value, String unit) {
        if (value == null || "unknown".equals(value) || "n/a".equals(value)) {
            return translate(value);
        }
        return value + " " + unit;
    }

    /**
     * Переводит служебные значения SWAPI (unknown, n/a, male …) на русский.
     *
     * @param value значение из JSON
     * @return переведённое или исходное значение
     */
    private static String translate(String value) {
        if (value == null) {
            return "нет данных";
        }
        return switch (value) {
            case "unknown" -> "неизвестно";
            case "n/a" -> "не применимо";
            case "none" -> "нет";
            case "male" -> "мужской";
            case "female" -> "женский";
            case "hermaphrodite" -> "гермафродит";
            default -> value;
        };
    }

    /**
     * Сжимает пробелы и обрезает длинный текст.
     *
     * @param text исходный текст
     * @param max  максимальная длина
     * @return сокращённый текст
     */
    static String shorten(String text, int max) {
        if (text == null) {
            return "нет данных";
        }
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() <= max ? flat : flat.substring(0, max).trim() + "…";
    }
}
