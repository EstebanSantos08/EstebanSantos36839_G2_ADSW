package modelo;

/**
 * Resultado de pago del dominio AgendaMed (RF-PAG-01): nunca almacena el numero completo de tarjeta.
 */
public class ResultadoPago {
    private final boolean aprobado;
    private final String codigoAutorizacion;
    private final String marcaTarjeta;
    private final String ultimos4Digitos;
    private final String mensaje;

    public ResultadoPago(boolean aprobado, String codigoAutorizacion, String marcaTarjeta,
                         String ultimos4Digitos, String mensaje) {
        this.aprobado = aprobado;
        this.codigoAutorizacion = codigoAutorizacion;
        this.marcaTarjeta = marcaTarjeta;
        this.ultimos4Digitos = ultimos4Digitos;
        this.mensaje = mensaje;
    }

    public boolean isAprobado() { return aprobado; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public String getMensaje() { return mensaje; }

    @Override
    public String toString() {
        return String.format("Aprobado=%s | Auth=%s | Tarjeta=%s ****%s | %s",
            aprobado, codigoAutorizacion, marcaTarjeta, ultimos4Digitos, mensaje);
    }
}
