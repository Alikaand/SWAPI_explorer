package ru.sut.swapi;

import ru.sut.swapi.dto.Film;
import ru.sut.swapi.dto.Person;
import ru.sut.swapi.dto.Planet;
import ru.sut.swapi.dto.Species;
import ru.sut.swapi.dto.Starship;
import ru.sut.swapi.dto.Vehicle;

/** Типы ресурсов SWAPI, с которыми умеет работать приложение. */
public enum ResourceType {
    PEOPLE("people", Person.class),
    PLANETS("planets", Planet.class),
    FILMS("films", Film.class),
    SPECIES("species", Species.class),
    STARSHIPS("starships", Starship.class),
    VEHICLES("vehicles", Vehicle.class);

    private final String path;
    private final Class<?> dtoClass;

    /**
     * Создаёт тип ресурса.
     *
     * @param path     сегмент URL коллекции SWAPI
     * @param dtoClass класс DTO для элементов этой коллекции
     */
    ResourceType(String path, Class<?> dtoClass) {
        this.path = path;
        this.dtoClass = dtoClass;
    }

    /**
     * Возвращает сегмент URL коллекции.
     *
     * @return например, {@code people}
     */
    public String getPath() { return path; }

    /**
     * Возвращает класс DTO для этого типа ресурса.
     *
     * @return класс DTO
     */
    public Class<?> getDtoClass() { return dtoClass; }

    /**
     * Находит тип ресурса по имени сегмента URL.
     *
     * @param value имя сегмента (people, planets и т. д.)
     * @return соответствующий тип
     * @throws IllegalArgumentException если такого типа нет
     */
    public static ResourceType fromPath(String value) {
        for (ResourceType type : values()) {
            if (type.path.equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный тип ресурса: " + value);
    }
}
