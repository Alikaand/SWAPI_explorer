package ru.sut.swapi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

class DictionaryLocatorTest {

    @Test
    void explicitArgumentWins() {
        assertEquals(Paths.get("custom", "words.txt"),
                DictionaryLocator.locate(new String[] {"custom/words.txt"}));
    }
}
