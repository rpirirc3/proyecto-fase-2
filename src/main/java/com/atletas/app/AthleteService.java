package com.atletas.app;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AthleteService {
    private final AthleteRepo repo;
    private final SessionHistory history;

    private static final String[] DEPARTAMENTOS = new String[]{
        "Alta Verapaz","Baja Verapaz","Chimaltenango","Chiquimula","El Progreso","Escuintla",
        "Guatemala","Huehuetenango","Izabal","Jalapa","Jutiapa","Petén","Quetzaltenango","Quiché",
        "Retalhuleu","Sacatepéquez","San Marcos","Santa Rosa","Sololá","Suchitepéquez","Totonicapán","Zacapa"
    };
    private boolean isValidDepartamento(String d) {
        if (d==null) return false;
        for (String x : DEPARTAMENTOS) if (x.equalsIgnoreCase(d.trim())) return true;
        return false;
    }

    public AthleteService(AthleteRepo repo, SessionHistory history) {
        this.repo = repo; this.history = history;
    }

    public Athlete crear(String nombre, int edad, String disciplina, String departamento, String nacionalidad, String fecha) {
        validate(nombre, edad, disciplina, departamento, nacionalidad, fecha);
        Athlete a = new Athlete(0, nombre.trim(), edad, disciplina.trim(), departamento.trim(), nacionalidad.trim(), LocalDate.parse(fecha));
        a = repo.save(a);
        history.log("CREAR_ATLETA", a.toString());
        return a;
    }
    public List<Athlete> listar() { return repo.findAll(); }
    public Athlete editar(int id, String nombre, int edad, String disciplina, String departamento, String nacionalidad, String fecha) {
        validate(nombre, edad, disciplina, departamento, nacionalidad, fecha);
        Athlete a = new Athlete(id, nombre.trim(), edad, disciplina.trim(), departamento.trim(), nacionalidad.trim(), LocalDate.parse(fecha));
        a = repo.save(a); history.log("EDITAR_ATLETA", a.toString()); return a;
    }
    public boolean eliminar(int id) { boolean ok = repo.deleteById(id); if (ok) history.log("ELIMINAR_ATLETA", ""+id); return ok; }

    public List<Athlete> buscar(String q) {
        q = q.toLowerCase();
        List<Athlete> res = new ArrayList<>();
        for (Athlete a : repo.findAll()) {
            if (a.getNombre().toLowerCase().contains(q) ||
                a.getDepartamento().toLowerCase().contains(q) ||
                a.getNacionalidad().toLowerCase().contains(q)) res.add(a);
        }
        history.log("BUSCAR_ATLETA", q + " -> " + res.size());
        return res;
    }

    private void validate(String nombre, int edad, String disciplina, String departamento, String nacionalidad, String fecha) {
        if (nombre==null || nombre.trim().length()<2) throw new IllegalArgumentException("Nombre inválido (mínimo 2 caracteres).");
        if (edad<10 || edad>100) throw new IllegalArgumentException("Edad fuera de rango (10..100).");
        if (disciplina==null || disciplina.trim().isEmpty()) throw new IllegalArgumentException("Disciplina obligatoria.");
        if (!isValidDepartamento(departamento)) throw new IllegalArgumentException("Departamento inválido de Guatemala.");
        if (nacionalidad==null || nacionalidad.trim().isEmpty()) throw new IllegalArgumentException("Nacionalidad obligatoria.");
        try { LocalDate.parse(fecha); } catch(Exception e) { throw new IllegalArgumentException("Fecha inválida (YYYY-MM-DD)."); }
    }
}
