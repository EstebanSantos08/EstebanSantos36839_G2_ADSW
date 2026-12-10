package servicio;

import builder.DirectorCita;
import java.time.LocalDateTime;
import java.util.List;
import modelo.Cita;
import modelo.EstadoCita;
import repositorio.CitaRepositorio;

public class CitaServicio {
    private final CitaRepositorio repositorio;
    private final DirectorCita director;

    public CitaServicio(CitaRepositorio repositorio, DirectorCita director) {
        this.repositorio = repositorio;
        this.director = director;
    }

    private void validarReglasDeAgenda(Cita nueva) {
        // RNF-04: Evitar doble reserva del mismo medico y fecha/hora
        boolean conflicto = repositorio.listar().stream().anyMatch(c ->
            c.getMedico().equalsIgnoreCase(nueva.getMedico()) &&
            c.getFechaHora().equals(nueva.getFechaHora()) &&
            c.getEstado() != EstadoCita.CANCELADA &&
            c.getEstado() != EstadoCita.EXPIRADA
        );
        if (conflicto) {
            throw new IllegalStateException("El horario seleccionado ya no esta disponible (RNF-04).");
        }
        // RF-CIT-02 / RF-CIT-03: Maximo 2 citas futuras en PENDIENTE_PAGO por paciente
        if (nueva.getEstado() == EstadoCita.PENDIENTE_PAGO) {
            long pendientes = repositorio.listar().stream().filter(c ->
                c.getCedulaPaciente().equals(nueva.getCedulaPaciente()) &&
                c.getEstado() == EstadoCita.PENDIENTE_PAGO
            ).count();
            if (pendientes >= 2) {
                throw new IllegalStateException("El paciente ya tiene 2 citas futuras en PENDIENTE_PAGO (RF-CIT-02/03).");
            }
        }
    }

    public Cita crearPreReservaWeb(String id, String cedula, String paciente, String sucursal,
                                   String especialidad, String medico, String tipoVisita,
                                   LocalDateTime fechaHora, double tarifa) {
        Cita cita = director.construirPreReservaWeb(id, cedula, paciente, sucursal,
            especialidad, medico, tipoVisita, fechaHora, tarifa);
        validarReglasDeAgenda(cita);
        repositorio.guardar(cita);
        return cita;
    }

    public Cita crearCitaRecepcion(String id, String cedula, String paciente, String sucursal,
                                   String especialidad, String medico, String tipoVisita,
                                   LocalDateTime fechaHora, double tarifa, String recepcionista) {
        Cita cita = director.construirCitaRecepcion(id, cedula, paciente, sucursal,
            especialidad, medico, tipoVisita, fechaHora, tarifa, recepcionista);
        validarReglasDeAgenda(cita);
        repositorio.guardar(cita);
        return cita;
    }

    public Cita crearCitaWalkIn(String id, String cedula, String paciente, String sucursal,
                                boolean atiendeWalkIn, String especialidad, String medico,
                                LocalDateTime fechaHora, double tarifa, String recepcionista) {
        Cita cita = director.construirWalkIn(id, cedula, paciente, sucursal, atiendeWalkIn,
            especialidad, medico, fechaHora, tarifa, recepcionista);
        validarReglasDeAgenda(cita);
        repositorio.guardar(cita);
        return cita;
    }

    public List<Cita> listarCitas() {
        return repositorio.listar();
    }
}
