package objetivo;

import modelo.ResultadoPago;

/** Interfaz Target que espera el dominio de AgendaMed para pagos PCI DSS (RF-PAG-01, RF-PAG-04). */
public interface PasarelaPago {
    ResultadoPago cobrar(String idCita, double montoUsd, String tokenTarjeta);
    boolean reversar(String codigoAutorizacion, double montoUsd);
}
