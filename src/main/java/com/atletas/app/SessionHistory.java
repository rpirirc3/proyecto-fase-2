package com.atletas.app;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SessionHistory {
    private final List<String> lines = new ArrayList<>();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Path historyFile;

    public SessionHistory(Path historyFile) {
        this.historyFile = historyFile;
        load();
    }
    private void load() {
        try {
            Files.createDirectories(historyFile.getParent());
            if (Files.exists(historyFile)) {
                lines.addAll(Files.readAllLines(historyFile, StandardCharsets.UTF_8));
            }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    public void log(String action, String detail) {
        String ts = LocalDateTime.now().format(fmt);
        String line = ts + " | " + action + " | " + detail;
        lines.add(line);
        try (BufferedWriter w = Files.newBufferedWriter(historyFile, StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND)) {
            w.write(line); w.newLine();
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    public List<String> getLines() { return new ArrayList<>(lines); }
}
