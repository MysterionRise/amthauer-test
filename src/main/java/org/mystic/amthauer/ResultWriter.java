package org.mystic.amthauer;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Writes one participant's answers to a new CSV file. Existing files are never overwritten. */
final class ResultWriter implements Closeable {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final Path file;
    private final BufferedWriter writer;

    private ResultWriter(Path file, BufferedWriter writer) {
        this.file = file;
        this.writer = writer;
    }

    static ResultWriter create(Path directory, String participant, LocalDateTime startedAt) throws IOException {
        Path file = directory.resolve("%s_%s.csv".formatted(safeFileName(participant), TIMESTAMP.format(startedAt)));
        ResultWriter results = new ResultWriter(file,
                Files.newBufferedWriter(file, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW));
        results.writeLine("task_id,raw_response,is_correct");
        results.flush();
        return results;
    }

    Path file() {
        return file;
    }

    void write(int task, String answer) throws IOException {
        writeLine("%d,%s,%b".formatted(task, answer, TestContent.isCorrect(task, answer)));
    }

    void flush() throws IOException {
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }

    private void writeLine(String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    private static String safeFileName(String name) {
        return name.strip().replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_");
    }
}
