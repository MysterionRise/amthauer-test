package org.mystic.amthauer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResultWriterTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 24, 9, 5, 7);

    @TempDir
    private Path directory;

    @Test
    void writesHeaderAndScoredAnswers() throws IOException {
        Path file;
        try (ResultWriter results = ResultWriter.create(directory, "Анна", START)) {
            results.write(1, "5");
            results.write(2, "1");
            results.write(3, "");
            file = results.file();
        }
        assertEquals("Анна_2026-12-24_09-05-07.csv", file.getFileName().toString());
        assertEquals(
                List.of("task_id,raw_response,is_correct", "1,5,true", "2,1,false", "3,,false"),
                Files.readAllLines(file));
    }

    @Test
    void neverOverwritesEarlierResults() throws IOException {
        ResultWriter.create(directory, "Анна", START).close();
        ResultWriter.create(directory, "Анна", START.plusSeconds(1)).close();
        assertThrows(FileAlreadyExistsException.class, () -> ResultWriter.create(directory, "Анна", START));
        try (var files = Files.list(directory)) {
            assertEquals(2, files.count());
        }
    }

    @Test
    void keepsTheFileInsideTheDirectoryWhateverTheName() throws IOException {
        try (ResultWriter results = ResultWriter.create(directory, " ../a/b\\c: ", START)) {
            assertEquals(directory, results.file().getParent());
            assertEquals(".._a_b_c__2026-12-24_09-05-07.csv", results.file().getFileName().toString());
        }
    }
}
