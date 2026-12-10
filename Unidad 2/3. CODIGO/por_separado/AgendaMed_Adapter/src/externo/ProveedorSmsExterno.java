package externo;

/** Adaptee 3: proveedor externo de SMS (exige telefono en formato internacional E.164 +593...). */
public class ProveedorSmsExterno {
    public String dispatchSms(String phoneE164, String shortText) {
        if (phoneE164 == null || !phoneE164.startsWith("+593")) {
            return "REJECTED_FORMAT";
        }
        System.out.println("   [SMS EXTERNO]  Destino: " + phoneE164 + " | Texto: " + shortText);
        return "SENT_OK";
    }
}
