package patron.adapter;

public interface PasarelaPago {
    String cobrar(String idCita, double montoUsd, String tokenTarjeta);
}
