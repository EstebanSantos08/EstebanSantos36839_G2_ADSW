package externo;

/**
 * Adaptee 1: API externa de pasarela certificada PCI DSS.
 * Trabaja en centavos enteros y retorna cadenas codificadas en lugar de objetos del dominio.
 */
public class ApiPasarelaPCI {
    public String executeChargeCents(String reference, int amountCents, String pciToken) {
        if (pciToken == null || !pciToken.startsWith("tok_")) {
            return "ERR|TOKEN_INVALIDO";
        }
        if (amountCents <= 0) {
            return "ERR|MONTO_INVALIDO";
        }
        return "OK|AUTH-" + Math.abs(reference.hashCode() % 100000) + "|VISA|4242";
    }

    public int executeRefundCents(String authCode, int amountCents) {
        return (authCode != null && authCode.startsWith("AUTH-") && amountCents > 0) ? 200 : 400;
    }
}
