package com.atletas.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AthleteCsvRepository implements AthleteRepo {
    private final Path dataPath;
    private int nextId = 1;

    public AthleteCsvRepository(Path dataPath) {
        this.dataPath = dataPath;
        ensureFile();
        loadNextId();
    }
    private void ensureFile() {
        try {
            Files.createDirectories(dataPath.getParent());
            if (!Files.exists(dataPath)) {
                try (BufferedWriter w = Files.newBufferedWriter(dataPath, StandardCharsets.UTF_8)) {
                    w.write(Athlete.csvHeader()); w.newLine();
                }
            }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    private void loadNextId() { for (Athlete a : findAll()) nextId = Math.max(nextId, a.getId()+1); }

    @Override public List<Athlete> findAll() {
        List<Athlete> list = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(dataPath, StandardCharsets.UTF_8)) {
            String line; boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) { first=false; continue; }
                if (line.isBlank()) continue;
                Athlete a = Athlete.fromCsv(line);
                if (a != null) list.add(a);
            }
        } catch (IOException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override public Athlete save(Athlete a) {
        if (a.getId()==0) a.setId(nextId++);
        List<Athlete> all = findAll();
        boolean replaced=false;
        for (int i=0;i<all.size();i++) if (all.get(i).getId()==a.getId()) { all.set(i,a); replaced=true; break; }
        if (!replaced) all.add(a);
        writeAll(all);
        return a;
    }
    @Override public boolean deleteById(int id) {
        List<Athlete> all = findAll();
        boolean changed = all.removeIf(x->x.getId()==id);
        if (changed) writeAll(all);
        return changed;
    }
    private void writeAll(List<Athlete> all) {
        try (BufferedWriter w = Files.newBufferedWriter(dataPath, StandardCharsets.UTF_8)) {
            w.write(Athlete.csvHeader()); w.newLine();
            for (Athlete a : all) { w.write(a.toCsv()); w.newLine(); }
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
