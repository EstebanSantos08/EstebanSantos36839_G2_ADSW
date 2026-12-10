import builder.DirectorCita;
import java.time.LocalDateTime;
import modelo.Cita;
import repositorio.CitaRepositorio;
import servicio.CitaServicio;

public class Main {
    public static void main(String[] args) {
        CitaServicio servicio = new CitaServicio(
            new CitaRepositorio(),
            new DirectorCita(new Cita.Builder())
        );

        System.out.println("=== AGENDAMED RENACER - PATRON BUILDER (RF-CIT-02, RF-CIT-03, RF-CIT-04) ===");

        // 1. RF-CIT-02: Pre-reserva web (bloqueo 10 min, > 2h anticipacion)
        Cita c1 = servicio.crearPreReservaWeb(
            "CIT-001", "1723456789", "Ana Torres", "Matriz Sur",
            "Cardiologia", "Dr. Carlos Perez", "Primera consulta",
            LocalDateTime.now().plusDays(1).withHour(10).withMinute(0), 35.00
        );
        System.out.println("[OK RF-CIT-02] " + c1);

        // 2. RF-CIT-03: Agendamiento por Recepcion (PENDIENTE_PAGO)
        Cita c2 = servicio.crearCitaRecepcion(
            "CIT-002", "1712345678", "Luis Mena", "La Arcadia",
            "Medicina General", "Dra. Maria Gomez", "Control",
            LocalDateTime.now().plusHours(1), 20.00, "Andrea Ruiz"
        );
        System.out.println("[OK RF-CIT-03] " + c2);

        // 3. RF-CIT-04: Walk-in valido en Sangolqui (dia actual)
        Cita c3 = servicio.crearCitaWalkIn(
            "CIT-003", "1798765432", "Carla Diaz", "Sangolqui", true,
            "Pediatria", "Dr. Jorge Vela",
            LocalDateTime.now().plusMinutes(20), 25.00, "Andrea Ruiz"
        );
        System.out.println("[OK RF-CIT-04] " + c3);

        // 4. Validacion centralizada: intento de Walk-in en sucursal no habilitada
        try {
            servicio.crearCitaWalkIn(
                "CIT-004", "1798765432", "Pedro Mora", "Matriz Sur", false,
                "Pediatria", "Dr. Jorge Vela", LocalDateTime.now().plusMinutes(30), 25.00, "Andrea Ruiz"
            );
        } catch (IllegalArgumentException ex) {
            System.out.println("[VALIDACION BUILDER] Rechazado correctamente: " + ex.getMessage());
        }
    }
}
