package com.atletas.app;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;

public class Reports {
    public static Path exportStatsCsv(int athleteId, TrainingService ts, Path outDir) {
        var st = ts.estadisticasDeAtleta(athleteId);
        try {
            Files.createDirectories(outDir);
            Path f = outDir.resolve("stats-atleta-" + athleteId + ".csv");
            try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
                w.write("sesiones,promedio,mejor"); w.newLine();
                w.write(st.sesiones + "," + st.promedio + "," + st.mejor); w.newLine();
                w.write("evolucion"); w.newLine();
                w.write("id,fecha,tipo,valor,ubicacionTipo,pais"); w.newLine();
                for (var t : st.evolucion) {
                    w.write(t.getId()+","+t.getFecha()+","+t.getTipo()+","+t.getValor()+","+t.getUbicacionTipo()+","+t.getPais());
                    w.newLine();
                }
            }
            return f;
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    public static Path exportPayrollCsv(int athleteId, YearMonth ym, PayrollService ps, Path outDir) {
        var d = ps.calcularPagoMensual(athleteId, ym);
        try {
            Files.createDirectories(outDir);
            Path f = outDir.resolve("pago-"+ athleteId + "-" + ym + ".csv");
            try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
                w.write("sesiones,internacionales,pago_sesiones,bonus_internacional,supero_mejor,bonus_mejor,total"); w.newLine();
                w.write(d.sesionesMes + "," + d.sesionesInternacionales + "," + d.pagoSesiones + "," + d.bonusInternacional + "," + d.superoMejor + "," + d.bonusMejor + "," + d.total);
            }
            return f;
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
