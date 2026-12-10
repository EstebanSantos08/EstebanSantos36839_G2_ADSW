import externo.ServiciosExternosSimulados;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.BloqueDisponibilidad;
import modelo.Cita;
import patron.adapter.AdaptadoresExternos;
import patron.adapter.Notificador;
import patron.adapter.PasarelaPago;
import patron.prototype.RegistroPlantillas;
import presentacion.VentanaAgendaMedIntegrado;

/**
 * Punto de entrada de AgendaMed Renacer Integrado.
 * Por defecto abre la interfaz grafica Swing; con "--cli" ejecuta la suite de validaciones por consola.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            ejecutarPruebasCLI();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new VentanaAgendaMedIntegrado().setVisible(true);
        });
    }

    private static void ejecutarPruebasCLI() {
        LocalDate manana = LocalDate.now().plusDays(1);
        if (manana.getDayOfWeek() == DayOfWeek.SUNDAY) manana = manana.plusDays(1);

        System.out.println("=== PRUEBAS INTEGRADO (MODULO 10 + RF-CFG-05 + PROTOTYPE + BUILDER + ADAPTER) ===");
        RegistroPlantillas<BloqueDisponibilidad> plantillas = new RegistroPlantillas<>();
        plantillas.registrar("MATRIZ_CARDIO_AM", new BloqueDisponibilidad(
            "PLANTILLA", "Matriz Sur", "CON-03", "Cardiologia", "Plantilla",
            LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(9, 30), 30
        ));
        BloqueDisponibilidad s1 = plantillas.obtenerClon("MATRIZ_CARDIO_AM");
        s1.asignar("BLQ-S1", "Dr. Carlos Perez", manana);

        Cita cita = new Cita.Builder()
            .id("CIT-2026-001")
            .paciente("1710034065", "Ana Torres")
            .ubicacion(s1.getSucursal(), false)
            .clinica(s1.getEspecialidad(), s1.getMedico(), "Primera consulta")
            .fechaHora(LocalDateTime.of(manana, LocalTime.of(10, 0)))
            .tarifa(35.00)
            .estado("PRE_RESERVADA")
            .construir();
        System.out.println("[OK BUILDER] " + cita);

        ServiciosExternosSimulados ext = new ServiciosExternosSimulados();
        PasarelaPago pasarela = AdaptadoresExternos.crearPasarela(ext);
        Notificador email = AdaptadoresExternos.crearEmail(ext);
        Notificador sms = AdaptadoresExternos.crearSms(ext);
        String auth = pasarela.cobrar(cita.getId(), cita.getTarifa(), "tok_visa_4242");
        cita.confirmarPago("REC-2026-000150", auth);
        email.enviar("ana.torres@espe.edu.ec", "Confirmacion", cita.getId());
        sms.enviar("0987654321", "AgendaMed", "CONFIRMADA");

        Cita clon = cita.clonar();
        LocalDate fecha2 = manana.plusDays(3);
        if (fecha2.getDayOfWeek() == DayOfWeek.SUNDAY) fecha2 = fecha2.plusDays(1);
        clon.reprogramar(fecha2.atTime(11, 0), "Dra. Elena Mora", "La Arcadia");
        System.out.println("[OK PROTOTYPE REPROG] " + clon);

        // Prueba cedula invalida Modulo 10
        try {
            new Cita.Builder().id("CIT-ERR").paciente("1710034069", "Error Mod10")
                .ubicacion("Matriz Sur", false).clinica("Cardiologia", "Dr. X", "Control")
                .fechaHora(manana.atTime(10, 0)).tarifa(20.0).estado("PRE_RESERVADA").construir();
        } catch (IllegalArgumentException e) {
            System.out.println("[OK MODULO 10] " + e.getMessage());
        }
    }
}
