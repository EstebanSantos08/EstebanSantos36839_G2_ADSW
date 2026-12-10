package adaptador;

import externo.ProveedorSmsExterno;
import objetivo.Notificador;

/** Adapter 3: adapta celular ecuatoriano 09XXXXXXXX a +5939XXXXXXXX para el proveedor SMS. */
public class SmsAdapter implements Notificador {
    private final ProveedorSmsExterno proveedor;

    public SmsAdapter(ProveedorSmsExterno proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public String getCanal() { return "SMS"; }

    @Override
    public boolean enviar(String destino, String asunto, String mensaje) {
        if (destino == null || !destino.matches("09\\d{8}")) {
            return false;
        }
        String e164 = "+593" + destino.substring(1);
        String textoCorto = asunto + ": " + mensaje;
        return "SENT_OK".equals(proveedor.dispatchSms(e164, textoCorto));
    }
}
