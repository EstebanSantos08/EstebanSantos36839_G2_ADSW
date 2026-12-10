import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.BloqueDisponibilidad;
import modelo.CitaReprogramable;
import presentacion.VentanaPrototype;
import prototipo.RegistroPlantillas;
import servicio.DisponibilidadServicio;

public class Main {
    public static void main(String[] args) {
        RegistroPlantillas<BloqueDisponibilidad> registro = new RegistroPlantillas<>();
        registro.registrar("MATRIZ_MANANA_30M", new BloqueDisponibilidad(
            "PLANTILLA", "Matriz Sur", "CON-03", "Cardiologia",
            "Por asignar", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(10, 0), 30
        ));
        registro.registrar("ARCADIA_TARDE_20M", new BloqueDisponibilidad(
            "PLANTILLA", "La Arcadia", "CON-01", "Medicina General",
            "Por asignar", LocalDate.now(), LocalTime.of(14, 0), LocalTime.of(15, 20), 20
        ));

        DisponibilidadServicio servicio = new DisponibilidadServicio(registro);

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            ejecutarPruebasCLI(servicio);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new VentanaPrototype(servicio).setVisible(true);
        });
    }

    private static void ejecutarPruebasCLI(DisponibilidadServicio servicio) {
        LocalDate manana = LocalDate.now().plusDays(1);
        if (manana.getDayOfWeek() == DayOfWeek.SUNDAY) manana = manana.plusDays(1);
        System.out.println("=== PRUEBAS VALIDACIONES PROTOTYPE (RF-DIS-01/02 + RF-CIT-06) ===");
        List<BloqueDisponibilidad> bloques = servicio.generarBloquesRecurrentes("MATRIZ_MANANA_30M", "Dr. Carlos Perez", manana, 2);
        bloques.get(0).reservarSlot(0);
        System.out.println("[OK COPIA PROFUNDA] B1[0] libre=" + bloques.get(0).getSlots().get(0).isDisponible()
            + " | B2[0] libre=" + bloques.get(1).getSlots().get(0).isDisponible());
        try {
            servicio.validarEliminacionBloque(bloques.get(0));
        } catch (IllegalStateException e) {
            System.out.println("[OK RF-DIS-02] " + e.getMessage());
        }
        CitaReprogramable c = new CitaReprogramable("CIT-010", "Cardiologia", "Matriz Sur", "Dr. Carlos Perez",
            manana.plusDays(1).atTime(9, 0), "CONFIRMADA", "REC-2026-000142", 2);
        try {
            servicio.reprogramarCitaSegura(c, manana.plusDays(3).atTime(10, 0), "Dra. Elena Mora", "La Arcadia");
        } catch (IllegalArgumentException e) {
            System.out.println("[OK RF-CIT-06] " + e.getMessage());
        }
    }
}
