package adaptador;

import externo.ApiPasarelaPCI;
import modelo.ResultadoPago;
import objetivo.PasarelaPago;

/** Adapter 1: traduce USD <-> centavos y respuestas crudas de la pasarela PCI DSS. */
public class PasarelaPagoAdapter implements PasarelaPago {
    private final ApiPasarelaPCI apiExterna;

    public PasarelaPagoAdapter(ApiPasarelaPCI apiExterna) {
        this.apiExterna = apiExterna;
    }

    @Override
    public ResultadoPago cobrar(String idCita, double montoUsd, String tokenTarjeta) {
        int centavos = (int) Math.round(montoUsd * 100);
        String respuesta = apiExterna.executeChargeCents(idCita, centavos, tokenTarjeta);
        String[] partes = respuesta.split("\\|");
        if ("OK".equals(partes[0])) {
            return new ResultadoPago(true, partes[1], partes[2], partes[3], "Pago aprobado PCI DSS");
        }
        return new ResultadoPago(false, null, "-", "0000", "Rechazado por pasarela: " + partes[1]);
    }

    @Override
    public boolean reversar(String codigoAutorizacion, double montoUsd) {
        int centavos = (int) Math.round(montoUsd * 100);
        return apiExterna.executeRefundCents(codigoAutorizacion, centavos) == 200;
    }
}
