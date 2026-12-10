package validacion;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Validaciones del SRS_PROPUESTA_1 centralizadas para el proyecto integrado.
 */
public final class ValidadorSRS {
    private ValidadorSRS() {}

    /** Algoritmo oficial Modulo 10 para cedulas ecuatorianas de 10 digitos (RF-PAC-01). */
    public static boolean esCedulaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;
        int prov = Integer.parseInt(cedula.substring(0, 2));
        if (!((prov >= 1 && prov <= 24) || prov == 30)) return false;
        if (Character.getNumericValue(cedula.charAt(2)) >= 6) return false;
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = Character.getNumericValue(cedula.charAt(i));
            int m = (i % 2 == 0) ? d * 2 : d;
            if (m >= 10) m -= 9;
            suma += m;
        }
        int verif = (10 - (suma % 10)) % 10;
        return verif == Character.getNumericValue(cedula.charAt(9));
    }

    /** Horario global RF-CFG-05: Lun-Vie 08:00-18:00, Sab 08:00-14:00, Dom cerrado. */
    public static void validarHorarioGlobal(LocalDateTime fh) {
        if (fh.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La clinica permanece cerrada los domingos (RF-CFG-05).");
        }
        LocalTime h = fh.toLocalTime();
        LocalTime fin = (fh.getDayOfWeek() == DayOfWeek.SATURDAY) ? LocalTime.of(14, 0) : LocalTime.of(18, 0);
        if (h.isBefore(LocalTime.of(8, 0)) || !h.isBefore(fin)) {
            throw new IllegalArgumentException("Hora fuera del horario global 08:00-" + fin + " (RF-CFG-05).");
        }
    }

    public static void validarTarifa(double tarifa) {
        if (tarifa <= 0 || Math.abs(tarifa - Math.round(tarifa * 100.0) / 100.0) > 1e-6) {
            throw new IllegalArgumentException("Tarifa invalida: debe ser > 0 con maximo 2 decimales (RF-CFG-03).");
        }
    }

    public static void validarCorreo(String correo) {
        if (correo == null || !correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Correo electronico invalido (RF-PAC-01).");
        }
    }

    public static void validarCelular(String celular) {
        if (celular == null || !celular.matches("09\\d{8}")) {
            throw new IllegalArgumentException("Celular invalido: debe cumplir la mascara 09XXXXXXXX (RF-PAC-01).");
        }
    }
}
