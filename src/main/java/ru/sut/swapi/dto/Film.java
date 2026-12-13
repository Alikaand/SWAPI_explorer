package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/** DTO ресурса SWAPI: Film. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Film {
    private String title;
    private int episodeId;
    private String openingCrawl;
    private String director;
    private String producer;
    private String releaseDate;
    private List<String> characters = new ArrayList<>();
    private List<String> planets = new ArrayList<>();
    private List<String> starships = new ArrayList<>();
    private List<String> vehicles = new ArrayList<>();
    private List<String> species = new ArrayList<>();
    private String created;
    private String edited;
    private String url;

    /**
     * Возвращает поле {@code title}.
     *
     * @return значение поля
     */
    public String getTitle() { return title; }

    /**
     * Задаёт поле {@code title}.
     *
     * @param title новое значение поля
     */
    public void setTitle(String title) { this.title = title; }

    /**
     * Возвращает поле {@code episode_id}.
     *
     * @return значение поля
     */
    public int getEpisodeId() { return episodeId; }

    /**
     * Задаёт поле {@code episode_id}.
     *
     * @param episodeId новое значение поля
     */
    public void setEpisodeId(int episodeId) { this.episodeId = episodeId; }

    /**
     * Возвращает поле {@code opening_crawl}.
     *
     * @return значение поля
     */
    public String getOpeningCrawl() { return openingCrawl; }

    /**
     * Задаёт поле {@code opening_crawl}.
     *
     * @param openingCrawl новое значение поля
     */
    public void setOpeningCrawl(String openingCrawl) { this.openingCrawl = openingCrawl; }

    /**
     * Возвращает поле {@code director}.
     *
     * @return значение поля
     */
    public String getDirector() { return director; }

    /**
     * Задаёт поле {@code director}.
     *
     * @param director новое значение поля
     */
    public void setDirector(String director) { this.director = director; }

    /**
     * Возвращает поле {@code producer}.
     *
     * @return значение поля
     */
    public String getProducer() { return producer; }

    /**
     * Задаёт поле {@code producer}.
     *
     * @param producer новое значение поля
     */
    public void setProducer(String producer) { this.producer = producer; }

    /**
     * Возвращает поле {@code release_date}.
     *
     * @return значение поля
     */
    public String getReleaseDate() { return releaseDate; }

    /**
     * Задаёт поле {@code release_date}.
     *
     * @param releaseDate новое значение поля
     */
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    /**
     * Возвращает поле {@code characters}.
     *
     * @return значение поля
     */
    public List<String> getCharacters() { return characters; }

    /**
     * Задаёт поле {@code characters}.
     *
     * @param characters новое значение поля
     */
    public void setCharacters(List<String> characters) { this.characters = characters; }

    /**
     * Возвращает поле {@code planets}.
     *
     * @return значение поля
     */
    public List<String> getPlanets() { return planets; }

    /**
     * Задаёт поле {@code planets}.
     *
     * @param planets новое значение поля
     */
    public void setPlanets(List<String> planets) { this.planets = planets; }

    /**
     * Возвращает поле {@code starships}.
     *
     * @return значение поля
     */
    public List<String> getStarships() { return starships; }

    /**
     * Задаёт поле {@code starships}.
     *
     * @param starships новое значение поля
     */
    public void setStarships(List<String> starships) { this.starships = starships; }

    /**
     * Возвращает поле {@code vehicles}.
     *
     * @return значение поля
     */
    public List<String> getVehicles() { return vehicles; }

    /**
     * Задаёт поле {@code vehicles}.
     *
     * @param vehicles новое значение поля
     */
    public void setVehicles(List<String> vehicles) { this.vehicles = vehicles; }

    /**
     * Возвращает поле {@code species}.
     *
     * @return значение поля
     */
    public List<String> getSpecies() { return species; }

    /**
     * Задаёт поле {@code species}.
     *
     * @param species новое значение поля
     */
    public void setSpecies(List<String> species) { this.species = species; }

    /**
     * Возвращает поле {@code created}.
     *
     * @return значение поля
     */
    public String getCreated() { return created; }

    /**
     * Задаёт поле {@code created}.
     *
     * @param created новое значение поля
     */
    public void setCreated(String created) { this.created = created; }

    /**
     * Возвращает поле {@code edited}.
     *
     * @return значение поля
     */
    public String getEdited() { return edited; }

    /**
     * Задаёт поле {@code edited}.
     *
     * @param edited новое значение поля
     */
    public void setEdited(String edited) { this.edited = edited; }

    /**
     * Возвращает поле {@code url}.
     *
     * @return значение поля
     */
    public String getUrl() { return url; }

    /**
     * Задаёт поле {@code url}.
     *
     * @param url новое значение поля
     */
    public void setUrl(String url) { this.url = url; }
}
