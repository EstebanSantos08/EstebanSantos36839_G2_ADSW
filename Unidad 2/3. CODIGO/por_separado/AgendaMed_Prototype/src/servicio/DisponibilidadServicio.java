package servicio;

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

    /** RF-DIS-01: Genera bloques con recurrencia semanal (hasta 12 semanas / 3 meses). */
    public List<BloqueDisponibilidad> generarBloquesRecurrentes(String clavePlantilla, String medico,
                                                                LocalDate fechaInicio, int semanas) {
        if (semanas < 1 || semanas > 12) {
            throw new IllegalArgumentException("La recurrencia semanal debe ser entre 1 y 12 semanas (RF-DIS-01).");
        }
        List<BloqueDisponibilidad> resultado = new ArrayList<>();
        for (int i = 0; i < semanas; i++) {
            BloqueDisponibilidad clon = registro.obtenerClon(clavePlantilla);
            clon.asignarInstancia("BLQ-" + (i + 1), medico, fechaInicio.plusWeeks(i));
            resultado.add(clon);
        }
        return resultado;
    }

    /** RF-CIT-06: Reprograma sobre un clon; si falla alguna regla, la cita original queda intacta. */
    public CitaReprogramable reprogramarCitaSegura(CitaReprogramable original, LocalDateTime nuevaFecha,
                                                   String nuevoMedico, String nuevaSucursal) {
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
