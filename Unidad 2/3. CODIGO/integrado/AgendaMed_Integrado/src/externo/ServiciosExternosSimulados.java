package externo;

public class ServiciosExternosSimulados {
    public String pciChargeCents(String ref, int cents, String token) {
        return (token != null && token.startsWith("tok_") && cents > 0)
            ? "OK|AUTH-" + Math.abs(ref.hashCode() % 100000) : "ERR|DECLINED";
    }
    public int smtpSend(String to, String subject, String body) {
        System.out.println("   [SMTP] -> " + to + " | " + subject + " | " + body);
        return 202;
    }
    public String smsDispatch(String e164, String text) {
        System.out.println("   [SMS]  -> " + e164 + " | " + text);
        return "SENT_OK";
    }
}
