package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import patron.prototype.Prototipo;
import validacion.ValidadorSRS;

/**
 * Entidad Cita: combina Builder (creacion validada RF-CIT-02/03/04)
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
    private String codigoAutorizacion;
    private boolean reembolsada;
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
        this.codigoAutorizacion = b.codigoAutorizacion;
        this.reembolsada = b.reembolsada;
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
        this.codigoAutorizacion = o.codigoAutorizacion;
        this.reembolsada = o.reembolsada;
        this.reprogramaciones = o.reprogramaciones;
    }

    @Override
    public Cita clonar() { return new Cita(this); }

    public void confirmarPago(String recibo, String auth) {
        if ("CONFIRMADA".equals(this.estado)) {
            throw new IllegalStateException("La cita " + id + " ya esta pagada/confirmada (RF-PAG-01).");
        }
        this.estado = "CONFIRMADA";
        this.numeroRecibo = recibo;
        this.codigoAutorizacion = auth;
    }

    public void marcarReembolsada() {
        if (reembolsada) throw new IllegalStateException("Esta cita ya fue reembolsada una vez (RF-PAG-04).");
        if (codigoAutorizacion == null) throw new IllegalStateException("Solo se reembolsan citas con pago en linea aprobado.");
        this.reembolsada = true;
        this.estado = "CANCELADA";
    }

    public void reprogramar(LocalDateTime nuevaFecha, String nuevoMedico, String nuevaSucursal) {
        if (this.fechaHora.isBefore(LocalDateTime.now().plusHours(4))) {
            throw new IllegalArgumentException("No se puede reprogramar con menos de 4 horas de anticipacion (RF-CIT-06).");
        }
        if (this.reprogramaciones >= 2) {
            throw new IllegalArgumentException("Maximo 2 reprogramaciones permitidas por paciente (RF-CIT-06).");
        }
        ValidadorSRS.validarHorarioGlobal(nuevaFecha);
        if (nuevaFecha.isBefore(LocalDateTime.now().plusHours(2))) {
            throw new IllegalArgumentException("La nueva fecha debe ser futura (minimo 2 horas adelante).");
        }
        this.fechaHora = nuevaFecha;
        this.medico = nuevoMedico;
        this.sucursal = nuevaSucursal;
        this.reprogramaciones++;
    }

    public String getId() { return id; }
    public String getCedulaPaciente() { return cedulaPaciente; }
    public String getNombrePaciente() { return nombrePaciente; }
    public String getSucursal() { return sucursal; }
    public String getEspecialidad() { return especialidad; }
    public String getMedico() { return medico; }
    public String getTipoVisita() { return tipoVisita; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getFechaHoraStr() { return fechaHora.format(FMT); }
    public double getTarifa() { return tarifa; }
    public String getEstado() { return estado; }
    public String getNumeroRecibo() { return numeroRecibo; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public int getReprogramaciones() { return reprogramaciones; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | %s - %s (%s) | %s | %s | USD %.2f | %s | Recibo: %s | Reprogs: %d/2",
            id, nombrePaciente, cedulaPaciente, sucursal, especialidad, tipoVisita, medico,
            fechaHora.format(FMT), tarifa, estado, numeroRecibo == null ? "-" : numeroRecibo, reprogramaciones);
    }

    public static class Builder {
        private String id, cedulaPaciente, nombrePaciente, sucursal, especialidad, medico, tipoVisita, estado, numeroRecibo, codigoAutorizacion;
        private boolean atiendeWalkIn, reembolsada;
        private LocalDateTime fechaHora;
        private double tarifa;
        private int reprogramaciones;

        public Builder id(String v) { this.id = v; return this; }
        public Builder paciente(String cedula, String nombre) { this.cedulaPaciente = cedula; this.nombrePaciente = nombre; return this; }
        public Builder ubicacion(String sucursal, boolean walkIn) { this.sucursal = sucursal; this.atiendeWalkIn = walkIn; return this; }
        public Builder clinica(String esp, String med, String tipo) { this.especialidad = esp; this.medico = med; this.tipoVisita = tipo; return this; }
        public Builder fechaHora(LocalDateTime fh) { this.fechaHora = fh; return this; }
        public Builder tarifa(double t) { this.tarifa = t; return this; }
        public Builder estado(String e) { this.estado = e; return this; }

        public Cita construir() {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("ID obligatorio.");
            if (!ValidadorSRS.esCedulaValida(cedulaPaciente)) {
                throw new IllegalArgumentException("Cedula ecuatoriana invalida segun Modulo 10 (RF-PAC-01).");
            }
            if (nombrePaciente == null || nombrePaciente.trim().length() < 3) {
                throw new IllegalArgumentException("Nombre del paciente obligatorio (minimo 3 caracteres).");
            }
            ValidadorSRS.validarTarifa(tarifa);
            if (fechaHora == null || estado == null) throw new IllegalArgumentException("Fecha/hora y estado obligatorios.");
            ValidadorSRS.validarHorarioGlobal(fechaHora);
            if (fechaHora.isAfter(LocalDateTime.now().plusDays(60))) {
                throw new IllegalArgumentException("Maximo 60 dias de anticipacion (RF-CIT-01).");
            }
            if ("Walk-in".equalsIgnoreCase(tipoVisita)) {
                if (!atiendeWalkIn) throw new IllegalArgumentException("La sucursal " + sucursal + " no atiende Walk-in (RF-CIT-04).");
                if (!fechaHora.toLocalDate().equals(LocalDate.now())) {
                    throw new IllegalArgumentException("Walk-in solo permitido para el dia actual (RF-CIT-04).");
                }
            }
            if ("PRE_RESERVADA".equals(estado) && fechaHora.isBefore(LocalDateTime.now().plusHours(2))) {
                throw new IllegalArgumentException("Pre-reserva web exige al menos 2 horas de anticipacion (RF-CIT-01).");
            }
            return new Cita(this);
        }
    }
}
