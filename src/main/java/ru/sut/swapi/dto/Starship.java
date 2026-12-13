package ru.sut.swapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

/** DTO ресурса SWAPI: Starship. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Starship {
    private String name;
    private String model;
    private String manufacturer;
    private String costInCredits;
    private String length;
    private String maxAtmospheringSpeed;
    private String crew;
    private String passengers;
    private String cargoCapacity;
    private String consumables;
    private String hyperdriveRating;
    @JsonProperty("MGLT")
    private String mglt;
    private String starshipClass;
    private List<String> pilots = new ArrayList<>();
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
     * Возвращает поле {@code model}.
     *
     * @return значение поля
     */
    public String getModel() { return model; }

    /**
     * Задаёт поле {@code model}.
     *
     * @param model новое значение поля
     */
    public void setModel(String model) { this.model = model; }

    /**
     * Возвращает поле {@code manufacturer}.
     *
     * @return значение поля
     */
    public String getManufacturer() { return manufacturer; }

    /**
     * Задаёт поле {@code manufacturer}.
     *
     * @param manufacturer новое значение поля
     */
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    /**
     * Возвращает поле {@code cost_in_credits}.
     *
     * @return значение поля
     */
    public String getCostInCredits() { return costInCredits; }

    /**
     * Задаёт поле {@code cost_in_credits}.
     *
     * @param costInCredits новое значение поля
     */
    public void setCostInCredits(String costInCredits) { this.costInCredits = costInCredits; }

    /**
     * Возвращает поле {@code length}.
     *
     * @return значение поля
     */
    public String getLength() { return length; }

    /**
     * Задаёт поле {@code length}.
     *
     * @param length новое значение поля
     */
    public void setLength(String length) { this.length = length; }

    /**
     * Возвращает поле {@code max_atmosphering_speed}.
     *
     * @return значение поля
     */
    public String getMaxAtmospheringSpeed() { return maxAtmospheringSpeed; }

    /**
     * Задаёт поле {@code max_atmosphering_speed}.
     *
     * @param maxAtmospheringSpeed новое значение поля
     */
    public void setMaxAtmospheringSpeed(String maxAtmospheringSpeed) { this.maxAtmospheringSpeed = maxAtmospheringSpeed; }

    /**
     * Возвращает поле {@code crew}.
     *
     * @return значение поля
     */
    public String getCrew() { return crew; }

    /**
     * Задаёт поле {@code crew}.
     *
     * @param crew новое значение поля
     */
    public void setCrew(String crew) { this.crew = crew; }

    /**
     * Возвращает поле {@code passengers}.
     *
     * @return значение поля
     */
    public String getPassengers() { return passengers; }

    /**
     * Задаёт поле {@code passengers}.
     *
     * @param passengers новое значение поля
     */
    public void setPassengers(String passengers) { this.passengers = passengers; }

    /**
     * Возвращает поле {@code cargo_capacity}.
     *
     * @return значение поля
     */
    public String getCargoCapacity() { return cargoCapacity; }

    /**
     * Задаёт поле {@code cargo_capacity}.
     *
     * @param cargoCapacity новое значение поля
     */
    public void setCargoCapacity(String cargoCapacity) { this.cargoCapacity = cargoCapacity; }

    /**
     * Возвращает поле {@code consumables}.
     *
     * @return значение поля
     */
    public String getConsumables() { return consumables; }

    /**
     * Задаёт поле {@code consumables}.
     *
     * @param consumables новое значение поля
     */
    public void setConsumables(String consumables) { this.consumables = consumables; }

    /**
     * Возвращает поле {@code hyperdrive_rating}.
     *
     * @return значение поля
     */
    public String getHyperdriveRating() { return hyperdriveRating; }

    /**
     * Задаёт поле {@code hyperdrive_rating}.
     *
     * @param hyperdriveRating новое значение поля
     */
    public void setHyperdriveRating(String hyperdriveRating) { this.hyperdriveRating = hyperdriveRating; }

    /**
     * Возвращает поле {@code MGLT}.
     *
     * @return значение поля
     */
    @JsonProperty("MGLT")
    public String getMglt() { return mglt; }

    /**
     * Задаёт поле {@code MGLT}.
     *
     * @param mglt новое значение поля
     */
    @JsonProperty("MGLT")
    public void setMglt(String mglt) { this.mglt = mglt; }

    /**
     * Возвращает поле {@code starship_class}.
     *
     * @return значение поля
     */
    public String getStarshipClass() { return starshipClass; }

    /**
     * Задаёт поле {@code starship_class}.
     *
     * @param starshipClass новое значение поля
     */
    public void setStarshipClass(String starshipClass) { this.starshipClass = starshipClass; }

    /**
     * Возвращает поле {@code pilots}.
     *
     * @return значение поля
     */
    public List<String> getPilots() { return pilots; }

    /**
     * Задаёт поле {@code pilots}.
     *
     * @param pilots новое значение поля
     */
    public void setPilots(List<String> pilots) { this.pilots = pilots; }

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
