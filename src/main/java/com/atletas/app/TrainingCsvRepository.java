package com.atletas.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TrainingCsvRepository implements TrainingRepo {
    private final Path dataPath;
    private int nextId = 1;
    public TrainingCsvRepository(Path dataPath) { this.dataPath = dataPath; ensureFile(); loadNextId(); }
    private void ensureFile() {
        try {
            Files.createDirectories(dataPath.getParent());
            if (!Files.exists(dataPath)) {
                try (BufferedWriter w = Files.newBufferedWriter(dataPath, StandardCharsets.UTF_8)) {
                    w.write(Training.csvHeader()); w.newLine();
                }
            }
        } catch(IOException e){ throw new RuntimeException(e); }
    }
    private void loadNextId() { for (Training t : findAll()) nextId = Math.max(nextId, t.getId()+1); }

    @Override public List<Training> findAll() {
        List<Training> list = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(dataPath, StandardCharsets.UTF_8)) {
            String line; boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) { first=false; continue; }
                if (line.isBlank()) continue;
                Training t = Training.fromCsv(line);
                if (t != null) list.add(t);
            }
        } catch (IOException e) { throw new RuntimeException(e); }
        return list;
    }
    @Override public List<Training> findByAthlete(int athleteId) {
        return findAll().stream().filter(t->t.getAthleteId()==athleteId).collect(Collectors.toList());
    }
    @Override public Training save(Training t) {
        if (t.getId()==0) t.setId(nextId++);
        List<Training> all = findAll();
        boolean replaced=false;
        for (int i=0;i<all.size();i++) if (all.get(i).getId()==t.getId()) { all.set(i,t); replaced=true; break; }
        if (!replaced) all.add(t);
        writeAll(all);
        return t;
    }
    @Override public boolean deleteById(int id) {
        List<Training> all = findAll();
        boolean changed = all.removeIf(x->x.getId()==id);
        if (changed) writeAll(all);
        return changed;
    }
    private void writeAll(List<Training> all) {
        try (BufferedWriter w = Files.newBufferedWriter(dataPath, StandardCharsets.UTF_8)) {
            w.write(Training.csvHeader()); w.newLine();
            for (Training t : all) { w.write(t.toCsv()); w.newLine(); }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
