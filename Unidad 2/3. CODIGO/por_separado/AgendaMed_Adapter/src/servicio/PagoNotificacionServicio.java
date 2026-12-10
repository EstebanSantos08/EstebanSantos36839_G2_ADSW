package servicio;

import java.util.HashSet;
import java.util.Set;
import modelo.ResultadoPago;
import objetivo.Notificador;
import objetivo.PasarelaPago;

public class PagoNotificacionServicio {
    private final PasarelaPago pasarela;
    private final Notificador email;
    private final Notificador sms;
    private final Set<String> citasPagadas = new HashSet<>();
    private final Set<String> authReembolsados = new HashSet<>();

    public PagoNotificacionServicio(PasarelaPago pasarela, Notificador email, Notificador sms) {
        this.pasarela = pasarela;
        this.email = email;
        this.sms = sms;
    }

    public ResultadoPago cobrarYNotificar(String idCita, double montoUsd, String tokenTarjeta,
                                          String correoPaciente, String celularPaciente) {
        if (idCita == null || idCita.isBlank()) throw new IllegalArgumentException("ID de cita obligatorio.");
        if (citasPagadas.contains(idCita)) {
            throw new IllegalStateException("La cita " + idCita + " ya tiene un pago aprobado; no se permite doble cobro (RF-PAG-01).");
        }
        if (montoUsd <= 0 || Math.abs(montoUsd - Math.round(montoUsd * 100.0) / 100.0) > 1e-6) {
            throw new IllegalArgumentException("Monto invalido: debe ser > 0 con maximo 2 decimales (RF-CFG-03).");
        }
        if (correoPaciente == null || !correoPaciente.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Correo electronico invalido (RF-PAC-01).");
        }
        if (celularPaciente == null || !celularPaciente.matches("09\\d{8}")) {
            throw new IllegalArgumentException("Celular invalido: debe cumplir la mascara 09XXXXXXXX (RF-PAC-01).");
        }

        ResultadoPago res = pasarela.cobrar(idCita, montoUsd, tokenTarjeta);
        if (res.isAprobado()) {
            citasPagadas.add(idCita);
            String msg = "Cita " + idCita + " CONFIRMADA. Auth: " + res.getCodigoAutorizacion();
            email.enviar(correoPaciente, "Confirmacion de Cita AgendaMed", msg);
            sms.enviar(celularPaciente, "AgendaMed", msg);
        }
        return res;
    }

    public boolean procesarReembolso(String codigoAutorizacion, double montoUsd, String correoPaciente) {
        if (codigoAutorizacion == null || codigoAutorizacion.isBlank()) {
            throw new IllegalArgumentException("Codigo de autorizacion obligatorio para reembolso.");
        }
        if (authReembolsados.contains(codigoAutorizacion)) {
            throw new IllegalStateException("El pago " + codigoAutorizacion + " ya fue reembolsado una vez (RF-PAG-04).");
        }
        boolean ok = pasarela.reversar(codigoAutorizacion, montoUsd);
        if (ok) {
            authReembolsados.add(codigoAutorizacion);
            email.enviar(correoPaciente, "Comprobante de Reembolso AgendaMed",
                "Reembolso 100% procesado (USD " + String.format("%.2f", montoUsd) + ").");
        }
        return ok;
    }
}
