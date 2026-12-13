package ru.sut.swapi;

/** Ошибка при обращении к SWAPI или разборе ответа. */
public class SwapiException extends RuntimeException {

    /**
     * Создаёт ошибку с сообщением.
     *
     * @param message описание проблемы
     */
    public SwapiException(String message) {
        super(message);
    }

    /**
     * Создаёт ошибку с сообщением и причиной.
     *
     * @param message описание проблемы
     * @param cause   исходное исключение
     */
    public SwapiException(String message, Throwable cause) {
        super(message, cause);
    }
}
