package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/** DTO ресурса SWAPI: Planet. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Planet {
    private String name;
    private String rotationPeriod;
    private String orbitalPeriod;
    private String diameter;
    private String climate;
    private String gravity;
    private String terrain;
    private String surfaceWater;
    private String population;
    private List<String> residents = new ArrayList<>();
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
     * Возвращает поле {@code rotation_period}.
     *
     * @return значение поля
     */
    public String getRotationPeriod() { return rotationPeriod; }

    /**
     * Задаёт поле {@code rotation_period}.
     *
     * @param rotationPeriod новое значение поля
     */
    public void setRotationPeriod(String rotationPeriod) { this.rotationPeriod = rotationPeriod; }

    /**
     * Возвращает поле {@code orbital_period}.
     *
     * @return значение поля
     */
    public String getOrbitalPeriod() { return orbitalPeriod; }

    /**
     * Задаёт поле {@code orbital_period}.
     *
     * @param orbitalPeriod новое значение поля
     */
    public void setOrbitalPeriod(String orbitalPeriod) { this.orbitalPeriod = orbitalPeriod; }

    /**
     * Возвращает поле {@code diameter}.
     *
     * @return значение поля
     */
    public String getDiameter() { return diameter; }

    /**
     * Задаёт поле {@code diameter}.
     *
     * @param diameter новое значение поля
     */
    public void setDiameter(String diameter) { this.diameter = diameter; }

    /**
     * Возвращает поле {@code climate}.
     *
     * @return значение поля
     */
    public String getClimate() { return climate; }

    /**
     * Задаёт поле {@code climate}.
     *
     * @param climate новое значение поля
     */
    public void setClimate(String climate) { this.climate = climate; }

    /**
     * Возвращает поле {@code gravity}.
     *
     * @return значение поля
     */
    public String getGravity() { return gravity; }

    /**
     * Задаёт поле {@code gravity}.
     *
     * @param gravity новое значение поля
     */
    public void setGravity(String gravity) { this.gravity = gravity; }

    /**
     * Возвращает поле {@code terrain}.
     *
     * @return значение поля
     */
    public String getTerrain() { return terrain; }

    /**
     * Задаёт поле {@code terrain}.
     *
     * @param terrain новое значение поля
     */
    public void setTerrain(String terrain) { this.terrain = terrain; }

    /**
     * Возвращает поле {@code surface_water}.
     *
     * @return значение поля
     */
    public String getSurfaceWater() { return surfaceWater; }

    /**
     * Задаёт поле {@code surface_water}.
     *
     * @param surfaceWater новое значение поля
     */
    public void setSurfaceWater(String surfaceWater) { this.surfaceWater = surfaceWater; }

    /**
     * Возвращает поле {@code population}.
     *
     * @return значение поля
     */
    public String getPopulation() { return population; }

    /**
     * Задаёт поле {@code population}.
     *
     * @param population новое значение поля
     */
    public void setPopulation(String population) { this.population = population; }

    /**
     * Возвращает поле {@code residents}.
     *
     * @return значение поля
     */
    public List<String> getResidents() { return residents; }

    /**
     * Задаёт поле {@code residents}.
     *
     * @param residents новое значение поля
     */
    public void setResidents(List<String> residents) { this.residents = residents; }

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
