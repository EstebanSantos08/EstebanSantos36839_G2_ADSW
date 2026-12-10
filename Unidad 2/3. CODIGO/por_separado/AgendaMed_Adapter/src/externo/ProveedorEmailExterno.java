package externo;

/** Adaptee 2: proveedor externo de correo electronico (SMTP/API). */
public class ProveedorEmailExterno {
    public int sendSmtpMessage(String to, String subject, String htmlBody) {
        if (to == null || !to.contains("@")) return 400;
        System.out.println("   [SMTP EXTERNO] Para: " + to + " | Asunto: " + subject);
        return 202;
    }
}
