package com.atletas.app;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path DATA = Path.of("data", "athletes.csv");
    private static final Path EXPORT = Path.of("export");
    private static final Path HISTORY_FILE = Path.of("data", "history.log");
    private static final Path TRAININGS = Path.of("data", "trainings.csv");

    public static void main(String[] args) {
        SessionHistory history = new SessionHistory(HISTORY_FILE);
        AthleteService athletes = new AthleteService(new AthleteCsvRepository(DATA), history);
        TrainingService trainings = new TrainingService(new TrainingCsvRepository(TRAININGS), history);
        PayrollService payroll = new PayrollService(trainings, athletes);
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n== Atletas (Fase 2) r11 ==");
            System.out.println("1) Registrar atleta");
            System.out.println("2) Listar atletas");
            System.out.println("3) Historial (persistente)");
            System.out.println("4) Buscar atleta (nombre/dep/nacionalidad)");
            System.out.println("5) Editar atleta (por id)");
            System.out.println("6) Eliminar atleta (por id)");
            System.out.println("7) Exportar atletas CSV");
            System.out.println("8) Registrar entrenamiento (con país si es internacional)");
            System.out.println("9) Ver entrenamientos por atleta");
            System.out.println("10) Ver todos los entrenamientos");
            System.out.println("11) Estadísticas de un atleta");
            System.out.println("12) Comparar nacional vs internacional");
            System.out.println("13) Calcular pago mensual de un atleta");
            System.out.println("14) Exportar estadísticas (CSV) de un atleta");
            System.out.println("15) Exportar planilla mensual (CSV) de un atleta");
            System.out.println("16) Exportar a JSON (atletas y entrenamientos)");
            System.out.println("17) Importar desde JSON (atletas y entrenamientos)");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> registrarAtleta(sc, athletes);
                    case "2" -> listarAtletas(athletes);
                    case "3" -> historial(history);
                    case "4" -> buscar(sc, athletes);
                    case "5" -> editarAtleta(sc, athletes);
                    case "6" -> eliminarAtleta(sc, athletes);
                    case "7" -> exportar(athletes);
                    case "8" -> registrarEntrenamiento(sc, trainings);
                    case "9" -> verEntrenamientosPorAtleta(sc, trainings);
                    case "10" -> verTodosEntrenamientos(trainings);
                    case "11" -> estadisticas(sc, trainings);
                    case "12" -> comparar(sc, trainings);
                    case "13" -> pagoMensual(sc, payroll);
                    case "14" -> exportStats(sc, trainings);
                    case "15" -> exportPayroll(sc, payroll);
                    case "16" -> exportJson(athletes, trainings);
                    case "17" -> importJson(athletes, trainings);
                    case "0" -> { System.out.println("Adiós!"); return; }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void registrarAtleta(Scanner sc, AthleteService service) {
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine();
        System.out.print("Edad (10..100): ");
        int edad = Integer.parseInt(sc.nextLine());
        System.out.print("Disciplina: ");
        String disciplina = sc.nextLine();
        System.out.print("Departamento de Guatemala: ");
        String departamento = sc.nextLine();
        System.out.print("Nacionalidad: ");
        String nacionalidad = sc.nextLine();
        System.out.print("Fecha de ingreso (YYYY-MM-DD): ");
        String fecha = sc.nextLine();
        var a = service.crear(nombre, edad, disciplina, departamento, nacionalidad, fecha);
        System.out.println("Creado: " + a);
    }

    private static void listarAtletas(AthleteService service) {
        List<Athlete> list = service.listar();
        if (list.isEmpty()) { System.out.println("(sin atletas)"); return; }
        list.forEach(System.out::println);
    }

    private static void historial(SessionHistory history) {
        var h = history.getLines();
        if (h.isEmpty()) { System.out.println("(historial vacío)"); return; }
        for (int i=0;i<h.size();i++) System.out.println((i+1)+") "+h.get(i));
    }

    private static void buscar(Scanner sc, AthleteService service) {
        System.out.print("Buscar por nombre/dep/nacionalidad: ");
        String q = sc.nextLine();
        var res = service.buscar(q);
        if (res.isEmpty()) System.out.println("Sin resultados."); else res.forEach(System.out::println);
    }

    private static void editarAtleta(Scanner sc, AthleteService service) {
        System.out.print("ID a editar: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Nuevo nombre completo: ");
        String nombre = sc.nextLine();
        System.out.print("Nueva edad (10..100): ");
        int edad = Integer.parseInt(sc.nextLine());
        System.out.print("Nueva disciplina: ");
        String disciplina = sc.nextLine();
        System.out.print("Nuevo departamento: ");
        String departamento = sc.nextLine();
        System.out.print("Nueva nacionalidad: ");
        String nacionalidad = sc.nextLine();
        System.out.print("Nueva fecha de ingreso (YYYY-MM-DD): ");
        String fecha = sc.nextLine();
        var a = service.editar(id, nombre, edad, disciplina, departamento, nacionalidad, fecha);
        System.out.println("Actualizado: " + a);
    }

    private static void eliminarAtleta(Scanner sc, AthleteService service) {
        System.out.print("ID a eliminar: ");
        int id = Integer.parseInt(sc.nextLine());
        boolean ok = service.eliminar(id);
        System.out.println(ok ? "Eliminado." : "No existe ese ID.");
    }

    private static void exportar(AthleteService service) {
        var list = service.listar();
        var file = Exporter.exportCsv(list, EXPORT);
        System.out.println("Exportado a: " + file);
    }

    private static void registrarEntrenamiento(Scanner sc, TrainingService ts) {
        System.out.print("ID del atleta: ");
        int athleteId = Integer.parseInt(sc.nextLine());
        System.out.print("Fecha (YYYY-MM-DD): ");
        String fecha = sc.nextLine();
        System.out.print("Tipo (resistencia, técnica, fuerza...): ");
        String tipo = sc.nextLine();
        System.out.print("Valor de rendimiento (segundos, kg, km, etc.): ");
        double valor = Double.parseDouble(sc.nextLine());
        System.out.print("Ubicación (nacional/internacional): ");
        String ubicacionTipo = sc.nextLine();
        String pais = "Guatemala";
        if (ubicacionTipo.equalsIgnoreCase("internacional")) {
            System.out.print("País donde entrenó: ");
            pais = sc.nextLine();
        }
        var t = ts.crear(athleteId, fecha, tipo, valor, ubicacionTipo, pais);
        System.out.println("Sesión registrada: " + t);
    }

    private static void verEntrenamientosPorAtleta(Scanner sc, TrainingService ts) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        var list = ts.listarPorAtleta(id);
        if (list.isEmpty()) System.out.println("(sin sesiones)"); else list.forEach(System.out::println);
    }

    private static void verTodosEntrenamientos(TrainingService ts) {
        var list = ts.listarTodos();
        if (list.isEmpty()) System.out.println("(sin sesiones)"); else list.forEach(System.out::println);
    }

    private static void estadisticas(Scanner sc, TrainingService ts) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        var stats = ts.estadisticasDeAtleta(id);
        if (stats.sesiones == 0) { System.out.println("(sin sesiones)"); return; }
        System.out.println("Sesiones: " + stats.sesiones);
        System.out.println(String.format(java.util.Locale.ROOT, "Promedio de rendimiento: %.3f", stats.promedio));
        System.out.println(String.format(java.util.Locale.ROOT, "Mejor marca: %.3f", stats.mejor));
        System.out.println("Evolución (por fecha):");
        for (var t : stats.evolucion) System.out.println("  " + t);
    }

    private static void comparar(Scanner sc, TrainingService ts) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        String r = ts.compararNacionalVsInternacional(id);
        System.out.println(r);
    }

    private static void pagoMensual(Scanner sc, PayrollService payroll) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Mes (YYYY-MM): ");
        String ymStr = sc.nextLine();
        java.time.YearMonth ym = java.time.YearMonth.parse(ymStr);
        var d = payroll.calcularPagoMensual(id, ym);
        System.out.println(d.toString());
    }

    private static void exportStats(Scanner sc, TrainingService ts) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        var f = Reports.exportStatsCsv(id, ts, Path.of("export"));
        System.out.println("Estadísticas exportadas: " + f);
    }

    private static void exportPayroll(Scanner sc, PayrollService ps) {
        System.out.print("ID del atleta: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Mes (YYYY-MM): ");
        var ym = java.time.YearMonth.parse(sc.nextLine());
        var f = Reports.exportPayrollCsv(id, ym, ps, Path.of("export"));
        System.out.println("Planilla exportada: " + f);
    }

    private static void exportJson(AthleteService as, TrainingService ts) {
        var a = as.listar();
        var t = ts.listarTodos();
        JsonIO.exportAthletes(a, Path.of("export","athletes.json"));
        JsonIO.exportTrainings(t, Path.of("export","trainings.json"));
        System.out.println("Exportado JSON en carpeta export/");
    }
    private static void importJson(AthleteService as, TrainingService ts) {
        var a = JsonIO.importAthletes(Path.of("export","athletes.json"));
        for (var x : a) as.editar(x.getId(), x.getNombre(), x.getEdad(), x.getDisciplina(), x.getDepartamento(), x.getNacionalidad(), x.getFechaIngreso().toString());
        var t = JsonIO.importTrainings(Path.of("export","trainings.json"));
        for (var s : t) ts.crear(s.getAthleteId(), s.getFecha().toString(), s.getTipo(), s.getValor(), s.getUbicacionTipo(), s.getPais());
        System.out.println("Importación desde JSON finalizada.");
    }
}
