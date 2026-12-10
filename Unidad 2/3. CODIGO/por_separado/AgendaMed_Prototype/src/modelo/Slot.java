package modelo;

import java.time.LocalTime;
import prototipo.Prototipo;

/**
 * Slot individual dentro de un bloque de disponibilidad. Implementa Prototipo para copia profunda.
 */
public class Slot implements Prototipo<Slot> {
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private boolean disponible;

    public Slot(LocalTime horaInicio, LocalTime horaFin, boolean disponible) {
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.disponible = disponible;
    }

    private Slot(Slot origen) {
        this(origen.horaInicio, origen.horaFin, origen.disponible);
    }

    @Override
    public Slot clonar() {
        return new Slot(this);
    }

    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return horaInicio + "-" + horaFin + (disponible ? "[LIBRE]" : "[RESERVADO]");
    }
}
