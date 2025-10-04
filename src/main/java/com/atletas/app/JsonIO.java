package com.atletas.app;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public class JsonIO {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public static void exportAthletes(List<Athlete> list, Path file) { write(file, gson.toJson(list)); }
    public static void exportTrainings(List<Training> list, Path file) { write(file, gson.toJson(list)); }
    public static List<Athlete> importAthletes(Path file) { return gson.fromJson(read(file), new TypeToken<List<Athlete>>(){}.getType()); }
    public static List<Training> importTrainings(Path file) { return gson.fromJson(read(file), new TypeToken<List<Training>>(){}.getType()); }
    private static void write(Path file, String content) { try { Files.createDirectories(file.getParent()); Files.writeString(file, content, StandardCharsets.UTF_8);} catch(IOException e){ throw new RuntimeException(e);} }
    private static String read(Path file) { try { return Files.readString(file, StandardCharsets.UTF_8);} catch(IOException e){ throw new RuntimeException(e);} }
}
