package ru.sut.swapi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DictionaryReloaderTest {

    @TempDir
    Path dir;

    private Path writeDictionary(int words) throws IOException {
        StringBuilder text = new StringBuilder("# тестовый словарь\n");
        for (int i = 0; i < words; i++) {
            text.append("слово").append(i).append("|people|Name").append(i).append('\n');
        }
        Path file = dir.resolve("dictionary.txt");
        Files.writeString(file, text.toString(), StandardCharsets.UTF_8);
        return file;
    }

    private void touch(Path file, long secondsAhead) throws IOException {
        Files.setLastModifiedTime(file, FileTime.from(Instant.now().plusSeconds(secondsAhead)));
    }

    @Test
    void changedFileIsReloadedAutomatically() throws IOException {
        Path file = writeDictionary(16);
        DictionaryReloader reloader = new DictionaryReloader(file);
        assertEquals(16, reloader.get().size());

        writeDictionary(20);
        touch(file, 10);
        assertEquals(20, reloader.get().size());
    }

    @Test
    void brokenFileKeepsPreviousDictionary() throws IOException {
        Path file = writeDictionary(16);
        DictionaryReloader reloader = new DictionaryReloader(file);

        Files.writeString(file, "это неверная строка", StandardCharsets.UTF_8);
        touch(file, 10);
        assertEquals(16, reloader.get().size());
    }

    @Test
    void manualReloadReadsFileAgain() throws IOException {
        Path file = writeDictionary(16);
        DictionaryReloader reloader = new DictionaryReloader(file);

        writeDictionary(18);
        assertEquals(18, reloader.reload().size());
    }
}
