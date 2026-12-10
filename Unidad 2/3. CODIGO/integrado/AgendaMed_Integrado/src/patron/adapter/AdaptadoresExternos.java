package patron.adapter;

import externo.ServiciosExternosSimulados;

public class AdaptadoresExternos {
    public static PasarelaPago crearPasarela(ServiciosExternosSimulados ext) {
        return (idCita, montoUsd, token) -> {
            String resp = ext.pciChargeCents(idCita, (int) Math.round(montoUsd * 100), token);
            if (!resp.startsWith("OK|")) throw new IllegalStateException("Pago rechazado por pasarela PCI DSS.");
            return resp.split("\\|")[1];
        };
    }

    public static Notificador crearEmail(ServiciosExternosSimulados ext) {
        return (destino, asunto, mensaje) -> ext.smtpSend(destino, asunto, mensaje) == 202;
    }

    public static Notificador crearSms(ServiciosExternosSimulados ext) {
        return (destino, asunto, mensaje) -> {
            String e164 = destino.startsWith("09") ? "+593" + destino.substring(1) : destino;
            return "SENT_OK".equals(ext.smsDispatch(e164, asunto + ": " + mensaje));
        };
    }
}
