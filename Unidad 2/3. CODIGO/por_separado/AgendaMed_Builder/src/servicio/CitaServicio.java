package servicio;

import builder.DirectorCita;
import java.time.LocalDateTime;
import java.util.List;
import modelo.Cita;
import repositorio.CitaRepositorio;

public class CitaServicio {
    private final CitaRepositorio repositorio;
    private final DirectorCita director;

    public CitaServicio(CitaRepositorio repositorio, DirectorCita director) {
        this.repositorio = repositorio;
        this.director = director;
    }

    public Cita crearPreReservaWeb(String id, String cedula, String paciente, String sucursal,
                                   String especialidad, String medico, String tipoVisita,
                                   LocalDateTime fechaHora, double tarifa) {
        Cita cita = director.construirPreReservaWeb(id, cedula, paciente, sucursal,
            especialidad, medico, tipoVisita, fechaHora, tarifa);
        repositorio.guardar(cita);
        return cita;
    }

    public Cita crearCitaRecepcion(String id, String cedula, String paciente, String sucursal,
                                   String especialidad, String medico, String tipoVisita,
                                   LocalDateTime fechaHora, double tarifa, String recepcionista) {
        Cita cita = director.construirCitaRecepcion(id, cedula, paciente, sucursal,
            especialidad, medico, tipoVisita, fechaHora, tarifa, recepcionista);
        repositorio.guardar(cita);
        return cita;
    }

    public Cita crearCitaWalkIn(String id, String cedula, String paciente, String sucursal,
                                boolean atiendeWalkIn, String especialidad, String medico,
                                LocalDateTime fechaHora, double tarifa, String recepcionista) {
        Cita cita = director.construirWalkIn(id, cedula, paciente, sucursal, atiendeWalkIn,
            especialidad, medico, fechaHora, tarifa, recepcionista);
        repositorio.guardar(cita);
        return cita;
    }

    public List<Cita> listarCitas() {
        return repositorio.listar();
    }
}
