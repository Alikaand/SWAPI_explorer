package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/** DTO ресурса SWAPI: Person. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Person {
    private String name;
    private String height;
    private String mass;
    private String hairColor;
    private String skinColor;
    private String eyeColor;
    private String birthYear;
    private String gender;
    private String homeworld;
    private List<String> films = new ArrayList<>();
    private List<String> species = new ArrayList<>();
    private List<String> vehicles = new ArrayList<>();
    private List<String> starships = new ArrayList<>();
    private String created;
    private String edited;
    private String url;

    /**
     * Возвращает поле {@code name}.
     *
     * @return значение поля
     */
    public String getName() { return name; }

    /**
     * Задаёт поле {@code name}.
     *
     * @param name новое значение поля
     */
    public void setName(String name) { this.name = name; }

    /**
     * Возвращает поле {@code height}.
     *
     * @return значение поля
     */
    public String getHeight() { return height; }

    /**
     * Задаёт поле {@code height}.
     *
     * @param height новое значение поля
     */
    public void setHeight(String height) { this.height = height; }

    /**
     * Возвращает поле {@code mass}.
     *
     * @return значение поля
     */
    public String getMass() { return mass; }

    /**
     * Задаёт поле {@code mass}.
     *
     * @param mass новое значение поля
     */
    public void setMass(String mass) { this.mass = mass; }

    /**
     * Возвращает поле {@code hair_color}.
     *
     * @return значение поля
     */
    public String getHairColor() { return hairColor; }

    /**
     * Задаёт поле {@code hair_color}.
     *
     * @param hairColor новое значение поля
     */
    public void setHairColor(String hairColor) { this.hairColor = hairColor; }

    /**
     * Возвращает поле {@code skin_color}.
     *
     * @return значение поля
     */
    public String getSkinColor() { return skinColor; }

    /**
     * Задаёт поле {@code skin_color}.
     *
     * @param skinColor новое значение поля
     */
    public void setSkinColor(String skinColor) { this.skinColor = skinColor; }

    /**
     * Возвращает поле {@code eye_color}.
     *
     * @return значение поля
     */
    public String getEyeColor() { return eyeColor; }

    /**
     * Задаёт поле {@code eye_color}.
     *
     * @param eyeColor новое значение поля
     */
    public void setEyeColor(String eyeColor) { this.eyeColor = eyeColor; }

    /**
     * Возвращает поле {@code birth_year}.
     *
     * @return значение поля
     */
    public String getBirthYear() { return birthYear; }

    /**
     * Задаёт поле {@code birth_year}.
     *
     * @param birthYear новое значение поля
     */
    public void setBirthYear(String birthYear) { this.birthYear = birthYear; }

    /**
     * Возвращает поле {@code gender}.
     *
     * @return значение поля
     */
    public String getGender() { return gender; }

    /**
     * Задаёт поле {@code gender}.
     *
     * @param gender новое значение поля
     */
    public void setGender(String gender) { this.gender = gender; }

    /**
     * Возвращает поле {@code homeworld}.
     *
     * @return значение поля
     */
    public String getHomeworld() { return homeworld; }

    /**
     * Задаёт поле {@code homeworld}.
     *
     * @param homeworld новое значение поля
     */
    public void setHomeworld(String homeworld) { this.homeworld = homeworld; }

    /**
     * Возвращает поле {@code films}.
     *
     * @return значение поля
     */
    public List<String> getFilms() { return films; }

    /**
     * Задаёт поле {@code films}.
     *
     * @param films новое значение поля
     */
    public void setFilms(List<String> films) { this.films = films; }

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
