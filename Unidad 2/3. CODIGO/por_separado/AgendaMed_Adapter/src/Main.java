import adaptador.EmailAdapter;
import adaptador.PasarelaPagoAdapter;
import adaptador.SmsAdapter;
import externo.ApiPasarelaPCI;
import externo.ProveedorEmailExterno;
import externo.ProveedorSmsExterno;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.ResultadoPago;
import presentacion.VentanaAdapter;
import servicio.PagoNotificacionServicio;

public class Main {
    public static void main(String[] args) {
        PagoNotificacionServicio servicio = new PagoNotificacionServicio(
            new PasarelaPagoAdapter(new ApiPasarelaPCI()),
            new EmailAdapter(new ProveedorEmailExterno()),
            new SmsAdapter(new ProveedorSmsExterno())
        );

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            ejecutarPruebasCLI(servicio);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new VentanaAdapter(servicio).setVisible(true);
        });
    }

    private static void ejecutarPruebasCLI(PagoNotificacionServicio servicio) {
        System.out.println("=== PRUEBAS VALIDACIONES ADAPTER (RF-PAG-01/04 + RF-CIT-08) ===");
        ResultadoPago r = servicio.cobrarYNotificar("CIT-001", 35.00, "tok_visa_983412", "ana.torres@espe.edu.ec", "0987654321");
        System.out.println("[OK PAGO] " + r);
        try {
            servicio.cobrarYNotificar("CIT-001", 35.00, "tok_visa_983412", "ana.torres@espe.edu.ec", "0987654321");
        } catch (IllegalStateException e) {
            System.out.println("[OK NO DOBLE COBRO] " + e.getMessage());
        }
        boolean ref1 = servicio.procesarReembolso(r.getCodigoAutorizacion(), 35.00, "ana.torres@espe.edu.ec");
        System.out.println("[OK REEMBOLSO] " + ref1);
        try {
            servicio.procesarReembolso(r.getCodigoAutorizacion(), 35.00, "ana.torres@espe.edu.ec");
        } catch (IllegalStateException e) {
            System.out.println("[OK NO DOBLE REEMBOLSO] " + e.getMessage());
        }
    }
}
