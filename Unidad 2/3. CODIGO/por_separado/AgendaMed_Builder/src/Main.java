import builder.DirectorCita;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.Cita;
import presentacion.VentanaBuilder;
import repositorio.CitaRepositorio;
import servicio.CitaServicio;

public class Main {
    public static void main(String[] args) {
        CitaServicio servicio = new CitaServicio(
            new CitaRepositorio(),
            new DirectorCita(new Cita.Builder())
        );

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            ejecutarPruebasCLI(servicio);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new VentanaBuilder(servicio).setVisible(true);
        });
    }

    private static void ejecutarPruebasCLI(CitaServicio servicio) {
        LocalDate manana = LocalDate.now().plusDays(1);
        if (manana.getDayOfWeek() == DayOfWeek.SUNDAY) manana = manana.plusDays(1);

        System.out.println("=== PRUEBAS VALIDACIONES BUILDER (MODULO 10 + RF-CFG-05 + RNF-04) ===");
        Cita c1 = servicio.crearPreReservaWeb("CIT-001", "1710034065", "Ana Torres", "Matriz Sur",
            "Cardiologia", "Dr. Carlos Perez", "Primera consulta", manana.atTime(10, 0), 35.00);
        System.out.println("[OK RF-CIT-02] " + c1);

        // Cedula invalida Modulo 10
        try {
            servicio.crearPreReservaWeb("CIT-002", "1710034069", "Mal Cedula", "Matriz Sur",
                "Cardiologia", "Dr. Carlos Perez", "Control", manana.atTime(11, 0), 35.00);
        } catch (IllegalArgumentException e) {
            System.out.println("[OK MOD-10] " + e.getMessage());
        }

        // Doble reserva mismo medico/hora (RNF-04)
        try {
            servicio.crearCitaRecepcion("CIT-003", "1710034065", "Otro Paciente", "Matriz Sur",
                "Cardiologia", "Dr. Carlos Perez", "Control", manana.atTime(10, 0), 35.00, "Andrea Ruiz");
        } catch (IllegalStateException e) {
            System.out.println("[OK RNF-04] " + e.getMessage());
        }
    }
}
