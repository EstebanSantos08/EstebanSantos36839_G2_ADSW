package builder;

import java.time.LocalDateTime;
import modelo.Cita;
import modelo.EstadoCita;

/**
 * Interfaz Builder del patron creacional Builder aplicado a AgendaMed Renacer.
 */
public interface CitaBuilder {
    CitaBuilder reiniciar();
    CitaBuilder conId(String id);
    CitaBuilder conPaciente(String cedula, String nombre);
    CitaBuilder conUbicacion(String sucursal, boolean atiendeWalkIn);
    CitaBuilder conDetalleClinico(String especialidad, String medico, String tipoVisita);
    CitaBuilder conFechaHora(LocalDateTime fechaHora);
    CitaBuilder conTarifa(double tarifa);
    CitaBuilder conEstadoInicial(EstadoCita estado);
    CitaBuilder conExpiracionPreReserva(int minutos);
    CitaBuilder conAnotacionRecepcion(String recepcionista);
    CitaBuilder conAsistenciaConfirmada(boolean confirmada);
    Cita construir();
}
