import adaptador.EmailAdapter;
import adaptador.PasarelaPagoAdapter;
import adaptador.SmsAdapter;
import externo.ApiPasarelaPCI;
import externo.ProveedorEmailExterno;
import externo.ProveedorSmsExterno;
import modelo.ResultadoPago;
import servicio.PagoNotificacionServicio;

public class Main {
    public static void main(String[] args) {
        PagoNotificacionServicio servicio = new PagoNotificacionServicio(
            new PasarelaPagoAdapter(new ApiPasarelaPCI()),
            new EmailAdapter(new ProveedorEmailExterno()),
            new SmsAdapter(new ProveedorSmsExterno())
        );

        System.out.println("=== AGENDAMED RENACER - PATRON ADAPTER (RF-PAG-01, RF-PAG-04, RF-CIT-08) ===");

        // 1. RF-PAG-01 + RF-CIT-08: Pago PCI DSS + Correo y SMS (sin WhatsApp)
        ResultadoPago pago = servicio.cobrarYNotificar(
            "CIT-001", 35.00, "tok_visa_983412", "ana.torres@espe.edu.ec", "0987654321"
        );
        System.out.println("[PAGO EN LINEA] " + pago);

        // 2. RF-PAG-04: Reembolso del 100% por cancelacion con > 4h de anticipacion
        boolean reembolsoOk = servicio.procesarReembolso(
            pago.getCodigoAutorizacion(), 35.00, "ana.torres@espe.edu.ec"
        );
        System.out.println("[REEMBOLSO 100%] Procesado: " + reembolsoOk);
    }
}
