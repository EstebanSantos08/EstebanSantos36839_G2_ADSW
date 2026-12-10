package servicio;

import modelo.ResultadoPago;
import objetivo.Notificador;
import objetivo.PasarelaPago;

public class PagoNotificacionServicio {
    private final PasarelaPago pasarela;
    private final Notificador email;
    private final Notificador sms;

    public PagoNotificacionServicio(PasarelaPago pasarela, Notificador email, Notificador sms) {
        this.pasarela = pasarela;
        this.email = email;
        this.sms = sms;
    }

    public ResultadoPago cobrarYNotificar(String idCita, double montoUsd, String tokenTarjeta,
                                          String correoPaciente, String celularPaciente) {
        ResultadoPago res = pasarela.cobrar(idCita, montoUsd, tokenTarjeta);
        if (res.isAprobado()) {
            String msg = "Cita " + idCita + " CONFIRMADA. Recibo REC-2026-000145. Auth: " + res.getCodigoAutorizacion();
            email.enviar(correoPaciente, "Confirmacion de Cita AgendaMed", msg);
            sms.enviar(celularPaciente, "AgendaMed", msg);
        }
        return res;
    }

    public boolean procesarReembolso(String codigoAutorizacion, double montoUsd, String correoPaciente) {
        boolean ok = pasarela.reversar(codigoAutorizacion, montoUsd);
        if (ok) {
            email.enviar(correoPaciente, "Comprobante de Reembolso AgendaMed",
                "Se proceso el reembolso del 100% (USD " + String.format("%.2f", montoUsd) + ").");
        }
        return ok;
    }
}
