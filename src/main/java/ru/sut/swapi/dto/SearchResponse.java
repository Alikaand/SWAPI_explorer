package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/** Обёртка постраничного ответа SWAPI: count, next, previous, results. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchResponse<T> {
    private int count;
    private String next;
    private String previous;
    private List<T> results = new ArrayList<>();

    /**
     * Возвращает поле {@code count}.
     *
     * @return значение поля
     */
    public int getCount() { return count; }

    /**
     * Задаёт поле {@code count}.
     *
     * @param count новое значение поля
     */
    public void setCount(int count) { this.count = count; }

    /**
     * Возвращает поле {@code next}.
     *
     * @return значение поля
     */
    public String getNext() { return next; }

    /**
     * Задаёт поле {@code next}.
     *
     * @param next новое значение поля
     */
    public void setNext(String next) { this.next = next; }

    /**
     * Возвращает поле {@code previous}.
     *
     * @return значение поля
     */
    public String getPrevious() { return previous; }

    /**
     * Задаёт поле {@code previous}.
     *
     * @param previous новое значение поля
     */
    public void setPrevious(String previous) { this.previous = previous; }

    /**
     * Возвращает поле {@code results}.
     *
     * @return значение поля
     */
    public List<T> getResults() { return results; }

    /**
     * Задаёт поле {@code results}.
     *
     * @param results новое значение поля
     */
    public void setResults(List<T> results) { this.results = results; }
}
