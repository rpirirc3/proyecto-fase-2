package com.atletas.app;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TrainingService {
    private final TrainingRepo repo;
    private final SessionHistory history;

    public static class Stats {
        public int sesiones;
        public double promedio;
        public double mejor;
        public List<Training> evolucion;
        public Stats(int s, double p, double m, List<Training> e) { sesiones=s; promedio=p; mejor=m; evolucion=e; }
    }

    public TrainingService(TrainingRepo repo, SessionHistory history) {
        this.repo = repo; this.history = history;
    }

    public Training crear(int athleteId, String fecha, String tipo, double valor, String ubicacionTipo, String pais) {
        validate(athleteId, fecha, tipo, valor, ubicacionTipo, pais);
        Training t = new Training(0, athleteId, LocalDate.parse(fecha), tipo.trim(), valor, ubicacionTipo.trim(), pais.trim());
        t = repo.save(t);
        history.log("CREAR_ENTRENAMIENTO", t.toString());
        return t;
    }

    public List<Training> listar() { return repo.findAll(); }
    public List<Training> listarTodos() { return repo.findAll(); }
    public List<Training> listarPorAtleta(int athleteId) { return repo.findByAthlete(athleteId); }

    public Stats estadisticasDeAtleta(int athleteId) {
        List<Training> list = new ArrayList<>(repo.findByAthlete(athleteId));
        list.sort(Comparator.comparing(Training::getFecha));
        int n = list.size();
        if (n==0) return new Stats(0,0,0,list);
        double sum = 0; double best = list.get(0).getValor();
        for (var t : list) { sum += t.getValor(); if (t.getValor()>best) best = t.getValor(); }
        return new Stats(n, sum/n, best, list);
    }

    public String compararNacionalVsInternacional(int athleteId) {
        List<Training> list = repo.findByAthlete(athleteId);
        if (list.isEmpty()) return "(sin sesiones)";
        double sumN=0; int nN=0; double sumI=0; int nI=0;
        for (var t: list) {
            boolean internacional = "internacional".equalsIgnoreCase(t.getUbicacionTipo());
            if (internacional) { sumI += t.getValor(); nI++; } else { sumN += t.getValor(); nN++; }
        }
        String avgN = nN==0? "N/A" : String.format(java.util.Locale.ROOT, "%.3f", sumN/nN);
        String avgI = nI==0? "N/A" : String.format(java.util.Locale.ROOT, "%.3f", sumI/nI);
        return "Promedio nacional: " + avgN + " ("+nN+") | Promedio internacional: " + avgI + " ("+nI+")";
    }

    private void validate(int athleteId, String fecha, String tipo, double valor, String ubicacionTipo, String pais) {
        if (athleteId<=0) throw new IllegalArgumentException("ID de atleta inválido.");
        try { LocalDate.parse(fecha); } catch(Exception e) { throw new IllegalArgumentException("Fecha inválida (YYYY-MM-DD)."); }
        if (tipo==null || tipo.trim().isEmpty()) throw new IllegalArgumentException("Tipo obligatorio.");
        if (Double.isNaN(valor) || Double.isInfinite(valor)) throw new IllegalArgumentException("Valor inválido.");
        if (ubicacionTipo==null) throw new IllegalArgumentException("Ubicación obligatoria.");
        String u = ubicacionTipo.toLowerCase().trim();
        if (!u.equals("nacional") && !u.equals("internacional")) throw new IllegalArgumentException("Ubicación debe ser 'nacional' o 'internacional'.");
        if (u.equals("nacional")) { if (pais==null || pais.isBlank()) pais="Guatemala"; }
        if (u.equals("internacional")) { if (pais==null || pais.isBlank() || pais.equalsIgnoreCase("Guatemala")) throw new IllegalArgumentException("Para internacional, especifique un país distinto de Guatemala."); }
    }
}
