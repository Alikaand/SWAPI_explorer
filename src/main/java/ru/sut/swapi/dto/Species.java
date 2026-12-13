package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/** DTO ресурса SWAPI: Species. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Species {
    private String name;
    private String classification;
    private String designation;
    private String averageHeight;
    private String skinColors;
    private String hairColors;
    private String eyeColors;
    private String averageLifespan;
    private String homeworld;
    private String language;
    private List<String> people = new ArrayList<>();
    private List<String> films = new ArrayList<>();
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
     * Возвращает поле {@code classification}.
     *
     * @return значение поля
     */
    public String getClassification() { return classification; }

    /**
     * Задаёт поле {@code classification}.
     *
     * @param classification новое значение поля
     */
    public void setClassification(String classification) { this.classification = classification; }

    /**
     * Возвращает поле {@code designation}.
     *
     * @return значение поля
     */
    public String getDesignation() { return designation; }

    /**
     * Задаёт поле {@code designation}.
     *
     * @param designation новое значение поля
     */
    public void setDesignation(String designation) { this.designation = designation; }

    /**
     * Возвращает поле {@code average_height}.
     *
     * @return значение поля
     */
    public String getAverageHeight() { return averageHeight; }

    /**
     * Задаёт поле {@code average_height}.
     *
     * @param averageHeight новое значение поля
     */
    public void setAverageHeight(String averageHeight) { this.averageHeight = averageHeight; }

    /**
     * Возвращает поле {@code skin_colors}.
     *
     * @return значение поля
     */
    public String getSkinColors() { return skinColors; }

    /**
     * Задаёт поле {@code skin_colors}.
     *
     * @param skinColors новое значение поля
     */
    public void setSkinColors(String skinColors) { this.skinColors = skinColors; }

    /**
     * Возвращает поле {@code hair_colors}.
     *
     * @return значение поля
     */
    public String getHairColors() { return hairColors; }

    /**
     * Задаёт поле {@code hair_colors}.
     *
     * @param hairColors новое значение поля
     */
    public void setHairColors(String hairColors) { this.hairColors = hairColors; }

    /**
     * Возвращает поле {@code eye_colors}.
     *
     * @return значение поля
     */
    public String getEyeColors() { return eyeColors; }

    /**
     * Задаёт поле {@code eye_colors}.
     *
     * @param eyeColors новое значение поля
     */
    public void setEyeColors(String eyeColors) { this.eyeColors = eyeColors; }

    /**
     * Возвращает поле {@code average_lifespan}.
     *
     * @return значение поля
     */
    public String getAverageLifespan() { return averageLifespan; }

    /**
     * Задаёт поле {@code average_lifespan}.
     *
     * @param averageLifespan новое значение поля
     */
    public void setAverageLifespan(String averageLifespan) { this.averageLifespan = averageLifespan; }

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
     * Возвращает поле {@code language}.
     *
     * @return значение поля
     */
    public String getLanguage() { return language; }

    /**
     * Задаёт поле {@code language}.
     *
     * @param language новое значение поля
     */
    public void setLanguage(String language) { this.language = language; }

    /**
     * Возвращает поле {@code people}.
     *
     * @return значение поля
     */
    public List<String> getPeople() { return people; }

    /**
     * Задаёт поле {@code people}.
     *
     * @param people новое значение поля
     */
    public void setPeople(List<String> people) { this.people = people; }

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
