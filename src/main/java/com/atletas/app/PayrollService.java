package com.atletas.app;

import java.time.YearMonth;
import java.util.Locale;

public class PayrollService {
    private double PAGO_POR_SESION = 50.0;
    private double BONUS_INTERNACIONAL = 30.0;
    private double BONUS_SUPERAR_MEJOR = 100.0;

    private final TrainingService trainings;
    private final AthleteService athletes;

    public PayrollService(TrainingService trainings, AthleteService athletes) {
        this.trainings = trainings; this.athletes = athletes;
    }

    private boolean mayorEsMejor(String tipo) {
        if (tipo==null) return true;
        String t = tipo.toLowerCase(Locale.ROOT);
        return !(t.contains("resistencia") || t.contains("tiempo"));
    }

    public static class DetallePago {
        public int sesionesMes;
        public int sesionesInternacionales;
        public double pagoSesiones;
        public double bonusInternacional;
        public boolean superoMejor;
        public double bonusMejor;
        public double total;
        @Override public String toString() {
            return String.format(Locale.ROOT, "Sesiones:%d | Internacionales:%d | Pago sesiones: Q%.2f | Bonus internacional: Q%.2f | Superó mejor: %s | Bonus mejor: Q%.2f | TOTAL: Q%.2f",
                    sesionesMes, sesionesInternacionales, pagoSesiones, bonusInternacional, superoMejor ? "sí" : "no", bonusMejor, total);
        }
    }

    public DetallePago calcularPagoMensual(int athleteId, YearMonth ym) {
        var todas = trainings.listarPorAtleta(athleteId);
        DetallePago d = new DetallePago();
        var mes = new java.util.ArrayList<Training>();
        for (var t : todas) if (YearMonth.from(t.getFecha()).equals(ym)) mes.add(t);

        d.sesionesMes = mes.size();
        d.pagoSesiones = d.sesionesMes * PAGO_POR_SESION;

        int internacionales = 0;
        for (var t : mes) if ("internacional".equalsIgnoreCase(t.getUbicacionTipo())) internacionales++;
        d.sesionesInternacionales = internacionales;
        d.bonusInternacional = internacionales * BONUS_INTERNACIONAL;

        if (!mes.isEmpty()) {
            boolean mayor = mayorEsMejor(mes.get(0).getTipo());
            Double mejorHistorico = null;
            for (var t : todas) {
                if (t.getFecha().isBefore(ym.atDay(1))) {
                    if (mejorHistorico==null) mejorHistorico = t.getValor();
                    else {
                        if (mayor) { if (t.getValor()>mejorHistorico) mejorHistorico = t.getValor(); }
                        else { if (t.getValor()<mejorHistorico) mejorHistorico = t.getValor(); }
                    }
                }
            }
            boolean supero = false;
            if (mejorHistorico==null) supero = true;
            else for (var t : mes) { if (mayor && t.getValor()>mejorHistorico) { supero=true; break; } if (!mayor && t.getValor()<mejorHistorico) { supero=true; break; } }
            d.superoMejor = supero;
            d.bonusMejor = supero ? BONUS_SUPERAR_MEJOR : 0.0;
        }

        d.total = d.pagoSesiones + d.bonusInternacional + d.bonusMejor;
        return d;
    }
}
