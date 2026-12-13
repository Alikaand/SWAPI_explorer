package ru.sut.swapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.sut.swapi.dto.Film;
import ru.sut.swapi.dto.Person;
import ru.sut.swapi.dto.Starship;

/** Проверка превращения JSON в DTO без обращения к сети. */
class DtoParsingTest {

    private final SwapiClient client = new SwapiClient();

    private static final String LUKE = """
            {"name":"Luke Skywalker","height":"172","mass":"77","hair_color":"blond",
             "skin_color":"fair","eye_color":"blue","birth_year":"19BBY","gender":"male",
             "homeworld":"https://swapi.dev/api/planets/1/",
             "films":["https://swapi.dev/api/films/1/","https://swapi.dev/api/films/2/"],
             "species":[],"vehicles":[],"starships":[],
             "created":"2014-12-09T13:50:51.644000Z","url":"https://swapi.dev/api/people/1/",
             "unexpected_field":"будет проигнорировано"}
            """;

    @Test
    void personFieldsAreMapped() {
        Person p = client.parseJson(LUKE, Person.class);
        assertEquals("Luke Skywalker", p.getName());
        assertEquals("blond", p.getHairColor());
        assertEquals("19BBY", p.getBirthYear());
        assertEquals(2, p.getFilms().size());
    }

    @Test
    void filmEpisodeIsInteger() {
        String json = "{\"title\":\"A New Hope\",\"episode_id\":4,\"director\":\"George Lucas\"}";
        Film f = client.parseJson(json, Film.class);
        assertEquals(4, f.getEpisodeId());
        assertEquals("A New Hope", f.getTitle());
    }

    @Test
    void upperCaseMgltFieldIsMapped() {
        String json = "{\"name\":\"X-wing\",\"MGLT\":\"100\",\"hyperdrive_rating\":\"1.0\"}";
        Starship s = client.parseJson(json, Starship.class);
        assertEquals("100", s.getMglt());
        assertEquals("1.0", s.getHyperdriveRating());
    }

    @Test
    void foreignHostIsRejected() {
        assertThrows(SwapiException.class,
                () -> client.getByUrl("https://example.org/api/people/1/", Person.class));
    }

    @Test
    void emptyBodyIsRejected() {
        assertThrows(SwapiException.class, () -> client.parseJson("", Person.class));
    }

    @Test
    void htmlInsteadOfJsonIsRejected() {
        assertThrows(SwapiException.class,
                () -> client.parseJson("<html><body>502 Bad Gateway</body></html>", Person.class));
    }

    @Test
    void nullResultsGiveEmptyList() {
        assertEquals(0, client.parseSearchResults("{\"count\":0,\"results\":null}", Person.class).size());
        assertEquals(0, client.parseSearchResults("{\"count\":0}", Person.class).size());
    }

    @Test
    void brokenJsonThrowsDomainException() {
        assertThrows(SwapiException.class, () -> client.parseJson("{not json", Person.class));
    }
}
