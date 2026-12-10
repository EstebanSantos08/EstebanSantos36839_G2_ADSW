package adaptador;

import externo.ProveedorEmailExterno;
import objetivo.Notificador;

/** Adapter 2: adapta el proveedor SMTP externo a la interfaz Notificador. */
public class EmailAdapter implements Notificador {
    private final ProveedorEmailExterno proveedor;

    public EmailAdapter(ProveedorEmailExterno proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public String getCanal() { return "CORREO"; }

    @Override
    public boolean enviar(String destino, String asunto, String mensaje) {
        String html = "<p>" + mensaje + "</p>";
        return proveedor.sendSmtpMessage(destino, asunto, html) == 202;
    }
}
