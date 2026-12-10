package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import prototipo.Prototipo;

/**
 * ConcretePrototype para reprogramacion segura de cita (RF-CIT-06).
 * Conserva estado, pago y recibo; permite validar el clon antes de reemplazar la cita original.
 */
public class CitaReprogramable implements Prototipo<CitaReprogramable> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String id;
    private final String especialidad;
    private String sucursal;
    private String medico;
    private LocalDateTime fechaHora;
    private final String estado;
    private final String numeroRecibo;
    private int reprogramacionesPaciente;

    public CitaReprogramable(String id, String especialidad, String sucursal, String medico,
                             LocalDateTime fechaHora, String estado, String numeroRecibo, int reprogs) {
        this.id = id;
        this.especialidad = especialidad;
        this.sucursal = sucursal;
        this.medico = medico;
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.numeroRecibo = numeroRecibo;
        this.reprogramacionesPaciente = reprogs;
    }

    private CitaReprogramable(CitaReprogramable o) {
        this(o.id, o.especialidad, o.sucursal, o.medico, o.fechaHora, o.estado, o.numeroRecibo, o.reprogramacionesPaciente);
    }

    @Override
    public CitaReprogramable clonar() {
        return new CitaReprogramable(this);
    }

    public void aplicarCambio(LocalDateTime nuevaFecha, String nuevoMedico, String nuevaSucursal) {
        this.fechaHora = nuevaFecha;
        this.medico = nuevoMedico;
        this.sucursal = nuevaSucursal;
        this.reprogramacionesPaciente++;
    }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public int getReprogramacionesPaciente() { return reprogramacionesPaciente; }
    public String getEstado() { return estado; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | %s | Estado: %s | Recibo: %s | Reprogs: %d/2",
            id, especialidad, sucursal, medico, fechaHora.format(FMT), estado, numeroRecibo, reprogramacionesPaciente);
    }
}
