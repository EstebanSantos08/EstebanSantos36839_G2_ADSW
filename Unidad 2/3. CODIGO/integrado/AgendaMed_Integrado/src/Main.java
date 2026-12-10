import externo.ServiciosExternosSimulados;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import modelo.BloqueDisponibilidad;
import modelo.Cita;
import patron.adapter.AdaptadoresExternos;
import patron.adapter.Notificador;
import patron.adapter.PasarelaPago;
import patron.prototype.RegistroPlantillas;

/**
 * Demostracion integrada de los 3 patrones (Prototype + Builder + Adapter)
 * trabajando juntos en un flujo real de AgendaMed Renacer.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println(" AGENDAMED RENACER - FLUJO INTEGRADO (PROTOTYPE + BUILDER + ADAPTER)");
        System.out.println("=========================================================================");

        // PASO 1: PROTOTYPE (RF-DIS-01) - Clonar jornada medica para 2 semanas
        RegistroPlantillas<BloqueDisponibilidad> plantillas = new RegistroPlantillas<>();
        plantillas.registrar("MATRIZ_CARDIO_AM", new BloqueDisponibilidad(
            "PLANTILLA", "Matriz Sur", "CON-03", "Cardiologia", "Plantilla",
            LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(9, 30), 30
        ));
        BloqueDisponibilidad semana1 = plantillas.obtenerClon("MATRIZ_CARDIO_AM");
        semana1.asignar("BLQ-S1", "Dr. Carlos Perez", LocalDate.now().plusDays(1));
        BloqueDisponibilidad semana2 = plantillas.obtenerClon("MATRIZ_CARDIO_AM");
        semana2.asignar("BLQ-S2", "Dr. Carlos Perez", LocalDate.now().plusDays(8));

        semana1.getSlots().get(0).setLibre(false); // Ocupa 08:00 en semana 1
        System.out.println("\n[1. PROTOTYPE - RF-DIS-01] Bloques clonados (copia profunda):");
        System.out.println("   " + semana1);
        System.out.println("   " + semana2);

        // PASO 2: BUILDER (RF-CIT-02) - Construir cita validada en PRE_RESERVADA
        LocalDateTime fechaCita = LocalDateTime.of(semana1.getFecha(), semana1.getSlots().get(0).getInicio());
        Cita cita = new Cita.Builder()
            .id("CIT-2026-001")
            .paciente("1723456789", "Ana Torres")
            .ubicacion(semana1.getSucursal())
            .clinica(semana1.getEspecialidad(), semana1.getMedico(), "Primera consulta")
            .fechaHora(fechaCita)
            .tarifa(35.00)
            .estado("PRE_RESERVADA")
            .construir();
        System.out.println("\n[2. BUILDER - RF-CIT-02] Cita construida y validada:");
        System.out.println("   " + cita);

        // PASO 3: ADAPTER (RF-PAG-01 + RF-CIT-08 + RF-DIS-05) - Cobrar PCI DSS y notificar Correo/SMS
        ServiciosExternosSimulados externos = new ServiciosExternosSimulados();
        PasarelaPago pasarela = AdaptadoresExternos.crearPasarela(externos);
        Notificador email = AdaptadoresExternos.crearEmail(externos);
        Notificador sms = AdaptadoresExternos.crearSms(externos);

        System.out.println("\n[3. ADAPTER - RF-PAG-01 / RF-CIT-08] Pago PCI DSS y notificaciones:");
        String auth = pasarela.cobrar(cita.getId(), cita.getTarifa(), "tok_visa_4242");
        cita.confirmarPago("REC-2026-000150");
        email.enviar("ana.torres@espe.edu.ec", "Cita Confirmada", cita.getId() + " Auth " + auth);
        sms.enviar("0987654321", "AgendaMed", "Cita " + cita.getId() + " CONFIRMADA");
        email.enviar("cperez@renacer.ec", "Nueva Cita (RF-DIS-05)", "Paciente Ana Torres agendada.");
        System.out.println("   Estado actualizado: " + cita);

        // PASO 4: PROTOTYPE (RF-CIT-06) - Reprogramar clonando sin perder estado ni recibo
        Cita reprogramada = cita.clonar();
        reprogramada.reprogramar(
            LocalDateTime.of(semana2.getFecha(), semana2.getSlots().get(1).getInicio()),
            "Dra. Elena Mora", "La Arcadia"
        );
        System.out.println("\n[4. PROTOTYPE - RF-CIT-06] Reprogramacion segura sobre clon:");
        System.out.println("   Original:     " + cita);
        System.out.println("   Reprogramada: " + reprogramada);
    }
}
