package modelo;

import builder.CitaBuilder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import validacion.ValidadorSRS;

/**
 * Producto inmutable del patron Builder.
 * Concentra las reglas del SRS (RF-CIT-01..04, RF-CFG-03/05, RF-PAC-01, RNF-06) en Builder.construir().
 */
public final class Cita {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String id;
    private final String cedulaPaciente;
    private final String nombrePaciente;
    private final String sucursal;
    private final String especialidad;
    private final String medico;
    private final String tipoVisita;
    private final LocalDateTime fechaHora;
    private final double tarifa;
    private final EstadoCita estado;
    private final LocalDateTime expiraEn;
    private final String anotacionOrigen;
    private final boolean asistenciaConfirmada;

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
        this.expiraEn = b.expiraEn;
        this.anotacionOrigen = b.anotacionOrigen;
        this.asistenciaConfirmada = b.asistenciaConfirmada;
    }

    public String getId() { return id; }
    public String getCedulaPaciente() { return cedulaPaciente; }
    public String getNombrePaciente() { return nombrePaciente; }
    public String getSucursal() { return sucursal; }
    public String getEspecialidad() { return especialidad; }
    public String getMedico() { return medico; }
    public String getTipoVisita() { return tipoVisita; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getFechaHoraFormateada() { return fechaHora.format(FMT); }
    public double getTarifa() { return tarifa; }
    public EstadoCita getEstado() { return estado; }
    public LocalDateTime getExpiraEn() { return expiraEn; }
    public String getAnotacionOrigen() { return anotacionOrigen; }
    public boolean isAsistenciaConfirmada() { return asistenciaConfirmada; }

    @Override
    public String toString() {
        return String.format(
            "[%s] %s (%s) | %s - %s (%s) | Medico: %s | %s | USD %.2f | Estado: %s | Confirmada: %s%s%s",
            id, nombrePaciente, cedulaPaciente, sucursal, especialidad, tipoVisita,
            medico, fechaHora.format(FMT), tarifa, estado, asistenciaConfirmada ? "Si" : "No",
            expiraEn != null ? " | Expira: " + expiraEn.format(FMT) : "",
            anotacionOrigen != null ? " | " + anotacionOrigen : ""
        );
    }

    public static class Builder implements CitaBuilder {
        private String id, cedulaPaciente, nombrePaciente, sucursal, especialidad, medico, tipoVisita, anotacionOrigen;
        private boolean atiendeWalkIn, asistenciaConfirmada;
        private LocalDateTime fechaHora, expiraEn;
        private double tarifa;
        private EstadoCita estado;

        @Override
        public CitaBuilder reiniciar() {
            id = cedulaPaciente = nombrePaciente = sucursal = especialidad = medico = tipoVisita = anotacionOrigen = null;
            atiendeWalkIn = asistenciaConfirmada = false;
            fechaHora = expiraEn = null;
            tarifa = 0.0;
            estado = null;
            return this;
        }

        @Override public CitaBuilder conId(String id) { this.id = id; return this; }
        @Override public CitaBuilder conPaciente(String cedula, String nombre) { this.cedulaPaciente = cedula; this.nombrePaciente = nombre; return this; }
        @Override public CitaBuilder conUbicacion(String sucursal, boolean atiendeWalkIn) { this.sucursal = sucursal; this.atiendeWalkIn = atiendeWalkIn; return this; }
        @Override public CitaBuilder conDetalleClinico(String esp, String med, String tipo) { this.especialidad = esp; this.medico = med; this.tipoVisita = tipo; return this; }
        @Override public CitaBuilder conFechaHora(LocalDateTime fh) { this.fechaHora = fh; return this; }
        @Override public CitaBuilder conTarifa(double tarifa) { this.tarifa = tarifa; return this; }
        @Override public CitaBuilder conEstadoInicial(EstadoCita estado) { this.estado = estado; return this; }
        @Override public CitaBuilder conExpiracionPreReserva(int minutos) { this.expiraEn = LocalDateTime.now().plusMinutes(minutos); return this; }
        @Override public CitaBuilder conAnotacionRecepcion(String rec) { this.anotacionOrigen = "Agendada por: Recepcionista " + rec; return this; }
        @Override public CitaBuilder conAsistenciaConfirmada(boolean ok) { this.asistenciaConfirmada = ok; return this; }

        @Override
        public Cita construir() {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("ID de cita obligatorio.");
            if (!ValidadorSRS.esCedulaEcuatorianaValida(cedulaPaciente)) {
                throw new IllegalArgumentException("Cedula ecuatoriana invalida segun algoritmo Modulo 10 (RF-PAC-01).");
            }
            if (nombrePaciente == null || nombrePaciente.trim().length() < 3) {
                throw new IllegalArgumentException("Nombre del paciente obligatorio (minimo 3 caracteres).");
            }
            if (sucursal == null || especialidad == null || medico == null || fechaHora == null) {
                throw new IllegalArgumentException("Sucursal, especialidad, medico y fecha/hora son obligatorios.");
            }
            ValidadorSRS.validarTarifa(tarifa);
            ValidadorSRS.validarHorarioGlobal(fechaHora);
            if (estado == null) {
                throw new IllegalArgumentException("Estado inicial obligatorio (RNF-06).");
            }
            if (fechaHora.isAfter(LocalDateTime.now().plusDays(60))) {
                throw new IllegalArgumentException("La busqueda/agendamiento abarca maximo 60 dias (RF-CIT-01).");
            }
            if ("Walk-in".equalsIgnoreCase(tipoVisita)) {
                if (!atiendeWalkIn) {
                    throw new IllegalArgumentException("La sucursal " + sucursal + " no atiende walk-in (RF-CIT-04).");
                }
                if (!fechaHora.toLocalDate().equals(LocalDate.now())) {
                    throw new IllegalArgumentException("Un walk-in solo se agenda para el dia en curso (RF-CIT-04).");
                }
            }
            if (estado == EstadoCita.PRE_RESERVADA && fechaHora.isBefore(LocalDateTime.now().plusHours(2))) {
                throw new IllegalArgumentException("En el portal del paciente no se ofrecen slots en menos de 2 horas (RF-CIT-01).");
            }
            return new Cita(this);
        }
    }
}
