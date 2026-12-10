package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import patron.prototype.Prototipo;

/**
 * Entidad Cita que combina Builder (construccion validada RF-CIT-02/03/04)
 * y Prototype (clonacion segura para reprogramacion RF-CIT-06).
 */
public class Cita implements Prototipo<Cita> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String id;
    private final String cedulaPaciente;
    private final String nombrePaciente;
    private String sucursal;
    private final String especialidad;
    private String medico;
    private final String tipoVisita;
    private LocalDateTime fechaHora;
    private final double tarifa;
    private String estado;
    private String numeroRecibo;
    private int reprogramaciones;

    private Cita(Builder b) {
        this.id = b.id;
        this.cedulaPaciente = b.cedulaPaciente;
        this.nombrePaciente = b.nombrePaciente;
        this.sucursal = b.sucursal;
        this.especialidad = b.especialidad;
        this.medico = b.medico;
        this.tipoVisita = b.tipoVisita;
        this.fechaHora = b.fechaHora;
        this.tarifa = b.tarifa;
        this.estado = b.estado;
        this.numeroRecibo = b.numeroRecibo;
        this.reprogramaciones = b.reprogramaciones;
    }

    private Cita(Cita o) {
        this.id = o.id;
        this.cedulaPaciente = o.cedulaPaciente;
        this.nombrePaciente = o.nombrePaciente;
        this.sucursal = o.sucursal;
        this.especialidad = o.especialidad;
        this.medico = o.medico;
        this.tipoVisita = o.tipoVisita;
        this.fechaHora = o.fechaHora;
        this.tarifa = o.tarifa;
        this.estado = o.estado;
        this.numeroRecibo = o.numeroRecibo;
        this.reprogramaciones = o.reprogramaciones;
    }

    @Override
    public Cita clonar() { return new Cita(this); }

    public void confirmarPago(String recibo) {
        this.estado = "CONFIRMADA";
        this.numeroRecibo = recibo;
    }

    public void reprogramar(LocalDateTime nuevaFecha, String nuevoMedico, String nuevaSucursal) {
        if (this.reprogramaciones >= 2) {
            throw new IllegalArgumentException("Maximo 2 reprogramaciones permitidas (RF-CIT-06).");
        }
        this.fechaHora = nuevaFecha;
        this.medico = nuevoMedico;
        this.sucursal = nuevaSucursal;
        this.reprogramaciones++;
    }

    public String getId() { return id; }
    public double getTarifa() { return tarifa; }
    public String getEstado() { return estado; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s - %s (%s) | %s | %s | USD %.2f | %s | Recibo: %s | Reprogs: %d/2",
            id, nombrePaciente, sucursal, especialidad, tipoVisita, medico,
            fechaHora.format(FMT), tarifa, estado, numeroRecibo == null ? "-" : numeroRecibo, reprogramaciones);
    }

    public static class Builder {
        private String id, cedulaPaciente, nombrePaciente, sucursal, especialidad, medico, tipoVisita, estado, numeroRecibo;
        private LocalDateTime fechaHora;
        private double tarifa;
        private int reprogramaciones;

        public Builder id(String v) { this.id = v; return this; }
        public Builder paciente(String cedula, String nombre) { this.cedulaPaciente = cedula; this.nombrePaciente = nombre; return this; }
        public Builder ubicacion(String sucursal) { this.sucursal = sucursal; return this; }
        public Builder clinica(String esp, String med, String tipo) { this.especialidad = esp; this.medico = med; this.tipoVisita = tipo; return this; }
        public Builder fechaHora(LocalDateTime fh) { this.fechaHora = fh; return this; }
        public Builder tarifa(double t) { this.tarifa = t; return this; }
        public Builder estado(String e) { this.estado = e; return this; }

        public Cita construir() {
            if (cedulaPaciente == null || !cedulaPaciente.matches("\\d{10}"))
                throw new IllegalArgumentException("Cedula invalida (10 digitos).");
            if (tarifa <= 0)
                throw new IllegalArgumentException("Tarifa debe ser > 0.");
            if (fechaHora == null || estado == null)
                throw new IllegalArgumentException("Fecha/hora y estado son obligatorios.");
            return new Cita(this);
        }
    }
}
