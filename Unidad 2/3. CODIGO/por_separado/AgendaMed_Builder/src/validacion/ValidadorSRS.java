package validacion;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Validaciones centralizadas basadas en SRS_PROPUESTA_1 (AgendaMed Renacer v4.0):
 * - Algoritmo Modulo 10 para cedula ecuatoriana (RF-PAC-01)
 * - Horario global de la clinica (RF-CFG-05)
 * - Formato de tarifa con maximo 2 decimales (RF-CFG-03)
 */
public final class ValidadorSRS {
    private ValidadorSRS() {}

    /** Valida cedula ecuatoriana de 10 digitos usando el algoritmo oficial Modulo 10. */
    public static boolean esCedulaEcuatorianaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) return false;
        int tercerDigito = Character.getNumericValue(cedula.charAt(2));
        if (tercerDigito >= 6) return false;

        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedula.charAt(i));
            int mult = (i % 2 == 0) ? digito * 2 : digito;
            if (mult >= 10) mult -= 9;
            suma += mult;
        }
        int verificadorCalculado = (10 - (suma % 10)) % 10;
        int verificadorReal = Character.getNumericValue(cedula.charAt(9));
        return verificadorCalculado == verificadorReal;
    }

    /** Valida horario global RF-CFG-05: Lun-Vie 08:00-18:00, Sab 08:00-14:00, Dom cerrado. */
    public static void validarHorarioGlobal(LocalDateTime fechaHora) {
        DayOfWeek dia = fechaHora.getDayOfWeek();
        LocalTime hora = fechaHora.toLocalTime();
        if (dia == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La clinica permanece cerrada los domingos (RF-CFG-05).");
        }
        LocalTime inicio = LocalTime.of(8, 0);
        LocalTime fin = (dia == DayOfWeek.SATURDAY) ? LocalTime.of(14, 0) : LocalTime.of(18, 0);
        if (hora.isBefore(inicio) || !hora.isBefore(fin)) {
            throw new IllegalArgumentException(
                "Horario fuera de atencion global (" + inicio + " a " + fin + ") (RF-CFG-05)."
            );
        }
    }

    /** Valida tarifa > 0 y maximo 2 decimales (RF-CFG-03). */
    public static void validarTarifa(double tarifa) {
        if (tarifa <= 0) {
            throw new IllegalArgumentException("La tarifa debe ser mayor a 0 USD (RF-CFG-03).");
        }
        double redondeado = Math.round(tarifa * 100.0) / 100.0;
        if (Math.abs(tarifa - redondeado) > 1e-6) {
            throw new IllegalArgumentException("La tarifa admite maximo 2 decimales (RF-CFG-03).");
        }
    }
}
