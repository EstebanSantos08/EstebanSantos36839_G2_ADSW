package servicio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import modelo.BloqueDisponibilidad;
import modelo.CitaReprogramable;
import prototipo.RegistroPlantillas;

public class DisponibilidadServicio {
    private final RegistroPlantillas<BloqueDisponibilidad> registro;

    public DisponibilidadServicio(RegistroPlantillas<BloqueDisponibilidad> registro) {
        this.registro = registro;
    }

    /** RF-DIS-01: Genera bloques con recurrencia semanal (1 a 12 semanas = 3 meses). */
    public List<BloqueDisponibilidad> generarBloquesRecurrentes(String clavePlantilla, String medico,
                                                                LocalDate fechaInicio, int semanas) {
        if (medico == null || medico.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre del medico es obligatorio.");
        }
        if (fechaInicio == null || fechaInicio.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser pasada (RF-DIS-01).");
        }
        if (fechaInicio.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("No se puede registrar disponibilidad en domingo (RF-CFG-05).");
        }
        if (semanas < 1 || semanas > 12) {
            throw new IllegalArgumentException("La recurrencia semanal debe ser entre 1 y 12 semanas (RF-DIS-01).");
        }
        List<BloqueDisponibilidad> resultado = new ArrayList<>();
        for (int i = 0; i < semanas; i++) {
            BloqueDisponibilidad clon = registro.obtenerClon(clavePlantilla);
            clon.asignarInstancia("BLQ-" + (i + 1), medico.trim(), fechaInicio.plusWeeks(i));
            resultado.add(clon);
        }
        return resultado;
    }

    /** RF-DIS-02: Impide eliminar un bloque que contiene al menos un slot reservado. */
    public void validarEliminacionBloque(BloqueDisponibilidad bloque) {
        boolean tieneReservas = bloque.getSlots().stream().anyMatch(s -> !s.isDisponible());
        if (tieneReservas) {
            throw new IllegalStateException("El bloque tiene citas reservadas; solicite su reasignacion a Recepcion (RF-DIS-02).");
        }
    }

    /** RF-CIT-06: Reprograma sobre un clon; si falla alguna regla, la cita original queda intacta. */
    public CitaReprogramable reprogramarCitaSegura(CitaReprogramable original, LocalDateTime nuevaFecha,
                                                   String nuevoMedico, String nuevaSucursal) {
        if (nuevaFecha == null || nuevaFecha.isBefore(LocalDateTime.now().plusHours(2))) {
            throw new IllegalArgumentException("La nueva fecha debe ser futura (minimo 2 horas adelante).");
        }
        if (nuevaFecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La clinica esta cerrada los domingos (RF-CFG-05).");
        }
        if (original.getFechaHora().isBefore(LocalDateTime.now().plusHours(4))) {
            throw new IllegalArgumentException("No puede reprogramarse con menos de 4 horas de anticipacion (RF-CIT-06).");
        }
        if (original.getReprogramacionesPaciente() >= 2) {
            throw new IllegalArgumentException("Limite maximo de 2 reprogramaciones alcanzado (RF-CIT-06).");
        }
        CitaReprogramable clon = original.clonar();
        clon.aplicarCambio(nuevaFecha, nuevoMedico, nuevaSucursal);
        return clon;
    }
}
