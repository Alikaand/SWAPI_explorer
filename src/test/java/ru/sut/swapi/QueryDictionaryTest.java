package ru.sut.swapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QueryDictionaryTest {

    private static final Path FILE = Paths.get("data", "dictionary.txt");

    @Test
    void dictionaryFileHasAllowedSize() throws IOException {
        QueryDictionary dictionary = QueryDictionary.load(FILE);
        assertTrue(dictionary.size() >= QueryDictionary.MIN_SIZE);
        assertTrue(dictionary.size() <= QueryDictionary.MAX_SIZE);
    }

    @Test
    void findIgnoresCaseSpacesAndYo() throws IOException {
        QueryDictionary dictionary = QueryDictionary.load(FILE);
        assertTrue(dictionary.find("  ЙОДА ").isPresent());
        assertTrue(dictionary.find("Luke   Skywalker").isPresent());
        assertEquals(ResourceType.PLANETS, dictionary.find("татуин").orElseThrow().type());
    }

    @Test
    void unknownWordIsNotFound() throws IOException {
        QueryDictionary dictionary = QueryDictionary.load(FILE);
        assertTrue(dictionary.find("тёмная сторона").isEmpty());
    }

    @Test
    void suggestionsHandleTypos() throws IOException {
        QueryDictionary dictionary = QueryDictionary.load(FILE);
        assertTrue(dictionary.suggest("татуен", 3).contains("татуин"));
    }

    @Test
    void tooSmallDictionaryIsRejected() {
        List<String> lines = List.of("йода|people|Yoda", "хот|planets|Hoth");
        assertThrows(IllegalStateException.class, () -> QueryDictionary.fromLines(lines));
    }

    @Test
    void brokenLineIsRejected() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            lines.add("слово" + i + "|people|Name" + i);
        }
        lines.add("строка без разделителей");
        assertThrows(IllegalArgumentException.class,
                () -> QueryDictionary.fromLines(lines));
    }

    @Test
    void levenshteinDistance() {
        assertEquals(0, QueryDictionary.levenshtein("yoda", "yoda"));
        assertEquals(1, QueryDictionary.levenshtein("yoda", "yodo"));
        assertEquals(3, QueryDictionary.levenshtein("abc", "xyz"));
    }
}
