package builder;

import java.time.LocalDateTime;
import modelo.Cita;
import modelo.EstadoCita;

/**
 * Director del patron Builder: encapsula las 3 recetas reales de creacion de citas del SRS.
 */
public class DirectorCita {
    private final CitaBuilder builder;

    public DirectorCita(CitaBuilder builder) {
        this.builder = builder;
    }

    /** RF-CIT-02: Pre-reserva web con bloqueo de 10 minutos. */
    public Cita construirPreReservaWeb(String id, String cedula, String paciente, String sucursal,
                                       String especialidad, String medico, String tipoVisita,
                                       LocalDateTime fechaHora, double tarifa) {
        return builder.reiniciar()
            .conId(id)
            .conPaciente(cedula, paciente)
            .conUbicacion(sucursal, false)
            .conDetalleClinico(especialidad, medico, tipoVisita)
            .conFechaHora(fechaHora)
            .conTarifa(tarifa)
            .conEstadoInicial(EstadoCita.PRE_RESERVADA)
            .conExpiracionPreReserva(10)
            .conAsistenciaConfirmada(false)
            .construir();
    }

    /** RF-CIT-03: Agendamiento directo por Recepcion sin bloqueo de 10 min. */
    public Cita construirCitaRecepcion(String id, String cedula, String paciente, String sucursal,
                                       String especialidad, String medico, String tipoVisita,
                                       LocalDateTime fechaHora, double tarifa, String recepcionista) {
        boolean confirmadaAuto = fechaHora.isBefore(LocalDateTime.now().plusHours(2));
        return builder.reiniciar()
            .conId(id)
            .conPaciente(cedula, paciente)
            .conUbicacion(sucursal, false)
            .conDetalleClinico(especialidad, medico, tipoVisita)
            .conFechaHora(fechaHora)
            .conTarifa(tarifa)
            .conEstadoInicial(EstadoCita.PENDIENTE_PAGO)
            .conAnotacionRecepcion(recepcionista)
            .conAsistenciaConfirmada(confirmadaAuto)
            .construir();
    }

    /** RF-CIT-04: Agendamiento Walk-in (solo Sangolqui / sucursales habilitadas, dia actual). */
    public Cita construirWalkIn(String id, String cedula, String paciente, String sucursal,
                                boolean atiendeWalkIn, String especialidad, String medico,
                                LocalDateTime fechaHora, double tarifa, String recepcionista) {
        return builder.reiniciar()
            .conId(id)
            .conPaciente(cedula, paciente)
            .conUbicacion(sucursal, atiendeWalkIn)
            .conDetalleClinico(especialidad, medico, "Walk-in")
            .conFechaHora(fechaHora)
            .conTarifa(tarifa)
            .conEstadoInicial(EstadoCita.CONFIRMADA)
            .conAnotacionRecepcion(recepcionista)
            .conAsistenciaConfirmada(true)
            .construir();
    }
}
