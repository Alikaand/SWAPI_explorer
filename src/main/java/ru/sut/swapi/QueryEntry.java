package ru.sut.swapi;

/**
 * Одна запись словаря: слово, которое вводит пользователь, тип ресурса SWAPI
 * и строка, которая уходит в параметр search.
 */
public record QueryEntry(String alias, ResourceType type, String searchTerm) {
}
