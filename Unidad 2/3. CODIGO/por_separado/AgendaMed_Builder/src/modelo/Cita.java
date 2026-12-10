package modelo;

import builder.CitaBuilder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Producto inmutable del patron Builder.
 * Concentra las reglas del SRS (RF-CIT-02, RF-CIT-03, RF-CIT-04, RNF-06) en Builder.construir().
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

    /**
     * ConcreteBuilder anidado: unico autorizado a invocar el constructor privado de Cita.
     */
    public static class Builder implements CitaBuilder {
        private String id;
        private String cedulaPaciente;
        private String nombrePaciente;
        private String sucursal;
        private boolean atiendeWalkIn;
        private String especialidad;
        private String medico;
        private String tipoVisita;
        private LocalDateTime fechaHora;
        private double tarifa;
        private EstadoCita estado;
        private LocalDateTime expiraEn;
        private String anotacionOrigen;
        private boolean asistenciaConfirmada;

        @Override
        public CitaBuilder reiniciar() {
            this.id = null;
            this.cedulaPaciente = null;
            this.nombrePaciente = null;
            this.sucursal = null;
            this.atiendeWalkIn = false;
            this.especialidad = null;
            this.medico = null;
            this.tipoVisita = null;
            this.fechaHora = null;
            this.tarifa = 0.0;
            this.estado = null;
            this.expiraEn = null;
            this.anotacionOrigen = null;
            this.asistenciaConfirmada = false;
            return this;
        }

        @Override
        public CitaBuilder conId(String id) { this.id = id; return this; }

        @Override
        public CitaBuilder conPaciente(String cedula, String nombre) {
            this.cedulaPaciente = cedula;
            this.nombrePaciente = nombre;
            return this;
        }

        @Override
        public CitaBuilder conUbicacion(String sucursal, boolean atiendeWalkIn) {
            this.sucursal = sucursal;
            this.atiendeWalkIn = atiendeWalkIn;
            return this;
        }

        @Override
        public CitaBuilder conDetalleClinico(String especialidad, String medico, String tipoVisita) {
            this.especialidad = especialidad;
            this.medico = medico;
            this.tipoVisita = tipoVisita;
            return this;
        }

        @Override
        public CitaBuilder conFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; return this; }

        @Override
        public CitaBuilder conTarifa(double tarifa) { this.tarifa = tarifa; return this; }

        @Override
        public CitaBuilder conEstadoInicial(EstadoCita estado) { this.estado = estado; return this; }

        @Override
        public CitaBuilder conExpiracionPreReserva(int minutos) {
            this.expiraEn = LocalDateTime.now().plusMinutes(minutos);
            return this;
        }

        @Override
        public CitaBuilder conAnotacionRecepcion(String recepcionista) {
            this.anotacionOrigen = "Agendada por: Recepcionista " + recepcionista;
            return this;
        }

        @Override
        public CitaBuilder conAsistenciaConfirmada(boolean confirmada) {
            this.asistenciaConfirmada = confirmada;
            return this;
        }

        @Override
        public Cita construir() {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("ID de cita obligatorio.");
            if (cedulaPaciente == null || !cedulaPaciente.matches("\\d{10}")) {
                throw new IllegalArgumentException("Cedula invalida: debe tener 10 digitos (RF-PAC-01).");
            }
            if (nombrePaciente == null || nombrePaciente.isBlank()) {
                throw new IllegalArgumentException("Nombre del paciente obligatorio.");
            }
            if (sucursal == null || especialidad == null || medico == null || fechaHora == null) {
                throw new IllegalArgumentException("Sucursal, especialidad, medico y fecha/hora son obligatorios.");
            }
            if (tarifa <= 0) {
                throw new IllegalArgumentException("La tarifa debe ser mayor a 0 USD (RF-CFG-03).");
            }
            if (estado == null) {
                throw new IllegalArgumentException("Estado inicial de la cita obligatorio (RNF-06).");
            }
            // Regla RF-CIT-04: Walk-in solo en sucursales habilitadas (Sangolqui) y para hoy
            if ("Walk-in".equalsIgnoreCase(tipoVisita)) {
                if (!atiendeWalkIn) {
                    throw new IllegalArgumentException("La sucursal " + sucursal + " no atiende walk-in (RF-CIT-04).");
                }
                if (!fechaHora.toLocalDate().equals(LocalDate.now())) {
                    throw new IllegalArgumentException("Un walk-in solo se agenda para el dia en curso (RF-CIT-04).");
                }
            }
            // Regla RF-CIT-01 / RF-CIT-02: Pre-reserva web requiere > 2 horas de anticipacion
            if (estado == EstadoCita.PRE_RESERVADA && fechaHora.isBefore(LocalDateTime.now().plusHours(2))) {
                throw new IllegalArgumentException("En el portal del paciente no se ofrecen slots en menos de 2 horas (RF-CIT-01).");
            }
            return new Cita(this);
        }
    }
}
