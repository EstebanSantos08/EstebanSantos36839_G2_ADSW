import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import modelo.BloqueDisponibilidad;
import modelo.CitaReprogramable;
import prototipo.RegistroPlantillas;
import servicio.DisponibilidadServicio;

public class Main {
    public static void main(String[] args) {
        RegistroPlantillas<BloqueDisponibilidad> registro = new RegistroPlantillas<>();
        registro.registrar("MATRIZ_MANANA_30M", new BloqueDisponibilidad(
            "PLANTILLA", "Matriz Sur", "CON-03", "Cardiologia",
            "Por asignar", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(10, 0), 30
        ));

        DisponibilidadServicio servicio = new DisponibilidadServicio(registro);

        System.out.println("=== AGENDAMED RENACER - PATRON PROTOTYPE (RF-DIS-01, RF-DIS-02, RF-CIT-06) ===");

        // 1. RF-DIS-01: Clonar jornada para 3 semanas consecutivas
        List<BloqueDisponibilidad> bloques = servicio.generarBloquesRecurrentes(
            "MATRIZ_MANANA_30M", "Dr. Carlos Perez", LocalDate.now().plusDays(1), 3
        );
        // Reservamos el primer slot de la semana 1 y verificamos que semana 2 y 3 siguen LIBRES (copia profunda)
        bloques.get(0).reservarSlot(0);
        for (BloqueDisponibilidad b : bloques) {
            System.out.println("[BLOQUE] " + b);
        }

        // 2. RF-CIT-06: Reprogramacion segura sobre clon conservando estado y recibo
        CitaReprogramable original = new CitaReprogramable(
            "CIT-010", "Cardiologia", "Matriz Sur", "Dr. Carlos Perez",
            LocalDateTime.now().plusDays(2).withHour(8).withMinute(0),
            "CONFIRMADA", "REC-2026-000142", 1
        );
        CitaReprogramable reprogramada = servicio.reprogramarCitaSegura(
            original, LocalDateTime.now().plusDays(5).withHour(9).withMinute(30),
            "Dra. Elena Mora", "La Arcadia"
        );
        System.out.println("[ORIGINAL INTACTA] " + original);
        System.out.println("[REPROGRAMADA]     " + reprogramada);

        // 3. Intento de 3ra reprogramacion (rechazado por RF-CIT-06)
        try {
            servicio.reprogramarCitaSegura(
                reprogramada, LocalDateTime.now().plusDays(7).withHour(10).withMinute(0),
                "Dr. Carlos Perez", "Matriz Sur"
            );
        } catch (IllegalArgumentException ex) {
            System.out.println("[VALIDACION RF-CIT-06] Rechazado correctamente: " + ex.getMessage());
        }
    }
}
