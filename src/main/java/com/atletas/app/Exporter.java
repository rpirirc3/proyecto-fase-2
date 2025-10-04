package com.atletas.app;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Exporter {
    public static Path exportCsv(List<Athlete> list, Path outDir) {
        try {
            Files.createDirectories(outDir);
            Path f = outDir.resolve("athletes.csv");
            try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
                w.write(Athlete.csvHeader()); w.newLine();
                for (Athlete a : list) { w.write(a.toCsv()); w.newLine(); }
            }
            return f;
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
